package gd.fintech.lms.swagger;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.webmvc.ui.SwaggerIndexTransformer;
import org.springdoc.webmvc.ui.SwaggerWelcomeCommon;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import gd.fintech.lms.common.CsrfToken;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

// API 문서 설정 (APP_SWAGGER_ENABLED=true일 때만 사용)
// 서버 주소는 접속한 주소와 컨텍스트 경로로 만들어지고, 프록시 뒤에서는 APP_FORWARD_HEADERS=native가 필요함
@Configuration
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true")
public class SwaggerConfig {
	public static final String SESSION = "session";
	public static final String CSRF = "csrf";
	
	private static final String DESCRIPTION = """
			LMS-X의 화면에서 사용하는 REST API 문서입니다. JSP 화면을 여는 주소는 포함하지 않습니다.
			
			**직접 실행하기 (Try it out)**
			1. 같은 브라우저에서 로그인 화면으로 로그인합니다. 세션 쿠키(`JSESSIONID`)는 자동으로 전송됩니다.
			2. 학생, 강사, 운영자 API는 해당 역할로 로그인해야 합니다. 다른 탭에서 역할을 바꿔 로그인하면 이 화면에도 바로 적용됩니다.
			3. 저장, 삭제 요청에 필요한 `X-CSRF-Token` 헤더는 이 화면이 현재 세션의 값으로 자동으로 넣습니다. 다른 도구에서는 `GET /csrfToken`으로 조회한 값을 넣어야 합니다.
			
			**실행한 결과는 실제 데이터에 반영됩니다.**
			
			**공통 응답**
			- 조회할 때 로그인하지 않았거나 역할이 다르면 로그인 화면이나 역할의 첫 화면으로 이동(302)합니다. 이 화면에서는 이동한 화면의 HTML이 200으로 표시됩니다.
			- 안내 문구가 있는 오류는 `X-Notice: true` 헤더와 함께 전달되며, `X-Requested-With: XMLHttpRequest` 헤더가 있으면 문구만, 없으면 HTML로 응답합니다.
			
			**실시간 채팅**
			
			메세지 전송은 WebSocket(`/chat`)을 사용하므로 이 문서의 대상이 아닙니다. 로그인한 세션으로 연결한 뒤 `{"type": "ENTER", "chatRoomId": "채팅방 고유번호"}`로 입장하고, `type`을 `CHAT`으로 바꿔 `message`를 함께 보냅니다. 메세지 저장은 `POST /auth/chat/insertChatList`가 담당합니다.
			""";
	
	@Bean
	public OpenAPI openApi() {
		return new OpenAPI()
				.info(new Info().title("LMS-X API").description(DESCRIPTION).version("1.0.0"))
				.components(new Components()
						.addSecuritySchemes(SESSION, new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.COOKIE).name("JSESSIONID")
								.description("로그인 세션 쿠키. 브라우저가 자동으로 전송하므로 직접 입력하지 않습니다."))
						.addSecuritySchemes(CSRF, new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER).name(CsrfToken.HEADER)
								.description("조회가 아닌 요청에 필요한 세션별 토큰. 이 화면에서는 자동으로 입력됩니다. 폼 전송은 `" + CsrfToken.PARAMETER + "` 값으로도 보낼 수 있습니다.")));
	}
	
	// 역할별로 나누고, 역할이 정해지지 않은 주소는 모두 공통에 표시
	@Bean
	public GroupedOpenApi commonApi() {
		return group("common", "공통").pathsToMatch("/**")
				.pathsToExclude("/auth/student/**", "/auth/teacher/**", "/auth/manager/**", "/auth/admin/**").build();
	}
	
	@Bean
	public GroupedOpenApi studentApi() {
		return group("student", "학생").pathsToMatch("/auth/student/**").build();
	}
	
	@Bean
	public GroupedOpenApi teacherApi() {
		return group("teacher", "강사").pathsToMatch("/auth/teacher/**").build();
	}
	
	@Bean
	public GroupedOpenApi managerApi() {
		return group("manager", "운영자").pathsToMatch("/auth/manager/**").build();
	}
	
	// 관리자 기능은 모두 JSP 화면이라 현재 REST API가 없음 (추가하면 자동으로 표시)
	@Bean
	public GroupedOpenApi adminApi() {
		return group("admin", "관리자").pathsToMatch("/auth/admin/**").build();
	}
	
	@Bean
	public SwaggerIndexTransformer swaggerIndexTransformer(SwaggerUiConfigProperties config, SwaggerUiOAuthProperties oauth,
			SwaggerWelcomeCommon welcome, ObjectMapperProvider objectMapperProvider) {
		return new CsrfIndexTransformer(config, oauth, welcome, objectMapperProvider);
	}
	
	private GroupedOpenApi.Builder group(String name, String displayName) {
		OpenApiCustomizer title = openApi -> openApi.getInfo().setTitle("LMS-X API - " + displayName);
		return GroupedOpenApi.builder().group(name).displayName(displayName)
				.addOpenApiCustomizer(title).addOpenApiCustomizer(new CommonResponses());
	}
	
	static SecurityRequirement requirement(boolean login, boolean csrf) {
		SecurityRequirement requirement = new SecurityRequirement();
		if (login) {
			requirement.addList(SESSION);
		}
		if (csrf) {
			requirement.addList(CSRF);
		}
		return requirement;
	}
}
