package gd.fintech.lms.swagger;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {"APP_SWAGGER_ENABLED=true", "APP_SWAGGER_ADMIN_ONLY=false", "APP_CONTEXT_PATH=/lms"})
class SwaggerPublicTest extends SwaggerTestSupport {
	
	@ParameterizedTest
	@ValueSource(strings = {"/swagger-ui/index.html", "/v3/api-docs", "/v3/api-docs/student"})
	void 로컬_개발_설정에서는_로그인_없이_열람(String path) throws Exception {
		assertEquals(200, get(path, 0).statusCode());
		assertEquals(200, get(path, 1).statusCode());
	}
}
