package gd.fintech.lms.swagger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {"APP_SWAGGER_ENABLED=true", "APP_SWAGGER_ADMIN_ONLY=true",
		"APP_CONTEXT_PATH=/lms", "APP_FORWARD_HEADERS=native"})
class SwaggerDocumentTest extends SwaggerTestSupport {
	private static final Set<String> GROUPS = Set.of("common", "student", "teacher", "manager", "admin");
	private static final Pattern SENSITIVE = Pattern.compile("(?i).*(password|passwd|pw)$");
	
	@Autowired @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping mapping;
	
	private JsonNode document(String path) throws Exception {
		var response = get(path, 4);
		assertEquals(200, response.statusCode(), path);
		return JsonMapper.shared().readTree(response.body());
	}
	
	// "GET /주소" 형식의 REST API와 화면 컨트롤러 목록
	private Map<String, HandlerMethod> mappings(boolean rest) {
		Map<String, HandlerMethod> result = new TreeMap<>();
		mapping.getHandlerMethods().forEach((info, handler) -> {
			boolean isRest = AnnotatedElementUtils.hasAnnotation(handler.getBeanType(), ResponseBody.class) || handler.hasMethodAnnotation(ResponseBody.class);
			if (handler.getBeanType().getPackageName().startsWith("gd.fintech.lms") && isRest == rest) {
				info.getMethodsCondition().getMethods().forEach(method -> info.getPatternValues()
						.forEach(path -> result.put(method + " " + (path.startsWith("/") ? path : "/" + path), handler)));
			}
		});
		return result;
	}
	
	private Map<String, JsonNode> operations(JsonNode document) {
		Map<String, JsonNode> result = new TreeMap<>();
		document.path("paths").properties().forEach(path -> path.getValue().properties()
				.forEach(method -> result.put(method.getKey().toUpperCase() + " " + path.getKey(), method.getValue())));
		return result;
	}
	
	@Test
	void 모든_REST_API가_문서와_그룹에_포함되고_화면은_제외() throws Exception {
		Set<String> rest = mappings(true).keySet();
		assertFalse(rest.isEmpty());
		assertEquals(rest, operations(document("/v3/api-docs")).keySet());
		
		Set<String> grouped = new TreeSet<>();
		int count = 0;
		for (String group : GROUPS) {
			Set<String> keys = operations(document("/v3/api-docs/" + group)).keySet();
			count += keys.size();
			grouped.addAll(keys);
		}
		assertEquals(rest, grouped);
		assertEquals(rest.size(), count, "두 그룹에 중복된 API");
		
		Set<String> views = mappings(false).keySet();
		assertFalse(views.isEmpty());
		assertTrue(views.stream().noneMatch(grouped::contains));
	}
	
	@Test
	void 설명과_응답_작성_여부() throws Exception {
		for (String group : GROUPS) {
			operations(document("/v3/api-docs/" + group)).forEach((key, operation) -> {
				boolean login = key.contains(" /auth/");
				// 로그아웃은 계정 상태를 확인하지 않아 이동하지 않음
				boolean redirect = login && !key.equals("POST /auth/Restlogout");
				boolean csrf = !key.startsWith("GET ");
				assertAll(key,
						() -> assertFalse(operation.path("summary").asString("").isBlank(), "summary"),
						() -> assertFalse(operation.path("tags").path(0).asString("").endsWith("-controller"), "tag"),
						() -> operation.path("parameters").forEach(parameter -> assertFalse(parameter.path("description").asString("").isBlank(), parameter.path("name").asString())),
						() -> operation.path("responses").properties().forEach(response -> assertFalse(response.getValue().path("description").asString("").isBlank(), response.getKey())),
						() -> operation.path("requestBody").path("content").forEach(content -> assertFalse(content.path("schema").path("required").isEmpty(), "required")),
						() -> operation.path("requestBody").path("content").forEach(content -> assertEquals("object", content.path("schema").path("type").asString(""))),
						() -> assertEquals(redirect, operation.path("responses").has("302")),
						() -> assertEquals(login, operation.path("security").path(0).has("session")),
						() -> assertEquals(csrf, operation.path("security").path(0).has("csrf")),
						() -> assertTrue(!csrf || operation.path("responses").has("403")));
			});
		}
	}
	
	@Test
	void 민감한_필드_제외() throws Exception {
		JsonNode schemas = document("/v3/api-docs").path("components").path("schemas");
		assertFalse(schemas.isEmpty());
		schemas.properties().forEach(schema -> schema.getValue().path("properties").propertyNames()
				.forEach(name -> assertFalse(SENSITIVE.matcher(name).matches(), schema.getKey() + "." + name)));
	}
	
	// 비밀번호는 요청 본문으로만 받고, 주소에 넣는 값이나 예시로 표시하지 않음
	@Test
	void 비밀번호_입력_형식() throws Exception {
		int count = 0;
		for (JsonNode operation : operations(document("/v3/api-docs")).values()) {
			operation.path("parameters").forEach(parameter -> assertFalse(SENSITIVE.matcher(parameter.path("name").asString()).matches(), parameter.toString()));
			for (JsonNode content : operation.path("requestBody").path("content")) {
				for (var property : content.path("schema").path("properties").properties()) {
					if (SENSITIVE.matcher(property.getKey()).matches()) {
						count++;
						JsonNode schema = property.getValue();
						assertTrue(schema.path("writeOnly").asBoolean(false), property.toString());
						assertEquals("password", schema.path("format").asString(""));
						assertFalse(schema.has("example"));
					}
				}
			}
		}
		assertEquals(4, count);
	}
	
	@Test
	void 프록시_뒤의_서버_주소() throws Exception {
		assertEquals("http://localhost:" + port + "/lms", document("/v3/api-docs/common").path("servers").path(0).path("url").asString());
		JsonNode proxied = JsonMapper.shared().readTree(get("/v3/api-docs/common", 4, "X-Forwarded-Proto", "https", "X-Forwarded-Host", "lms.example.com", "X-Forwarded-Port", "443").body());
		assertEquals("https://lms.example.com/lms", proxied.path("servers").path(0).path("url").asString());
	}
	
	@Test
	void 화면_스크립트에_토큰_설정_포함() throws Exception {
		String script = get("/swagger-ui/swagger-initializer.js", 4).body();
		assertTrue(script.contains("../csrfToken") && script.contains("X-CSRF-Token"), script);
		assertTrue(document("/csrfToken").has("token"));
	}
	
	@ParameterizedTest
	@ValueSource(strings = {"/swagger-ui.html", "/swagger-ui/index.html", "/swagger-ui/swagger-initializer.js", "/v3/api-docs", "/v3/api-docs.yaml",
			"/v3/api-docs/student", "/v3/api-docs.yaml/student", "/v3/api-docs/swagger-config", "/webjars/swagger-ui/index.html", "/v3/api-docs/", "//v3/api-docs", "/v3/api%2Ddocs", "/v3;a=b/api-docs"})
	void 관리자가_아니면_거부(String path) throws Exception {
		for (int level : List.of(0, 1, 2, 3)) {
			assertEquals(403, get(path, level).statusCode(), path + " " + level);
		}
	}
	
	@Test
	void 탈퇴한_관리자는_거부() throws Exception {
		assertEquals(200, get("/v3/api-docs", 4).statusCode());
		Mockito.when(accessMapper.isActiveAccount("tester", 4)).thenReturn(false);
		assertEquals(403, get("/v3/api-docs", 4).statusCode());
	}
}
