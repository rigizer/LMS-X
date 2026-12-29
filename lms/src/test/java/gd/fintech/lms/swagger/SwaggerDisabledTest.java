package gd.fintech.lms.swagger;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {"APP_SWAGGER_ENABLED=false", "APP_CONTEXT_PATH=/lms"})
class SwaggerDisabledTest extends SwaggerTestSupport {
	
	@ParameterizedTest
	@ValueSource(strings = {"/swagger-ui.html", "/swagger-ui/index.html", "/swagger-ui/swagger-initializer.js", "/v3/api-docs", "/v3/api-docs.yaml",
			"/v3/api-docs/student", "/v3/api-docs/swagger-config", "/webjars/swagger-ui/index.html"})
	void 끄면_관리자도_404(String path) throws Exception {
		assertEquals(404, get(path, 4).statusCode());
		assertEquals(404, get(path, 0).statusCode());
	}
}
