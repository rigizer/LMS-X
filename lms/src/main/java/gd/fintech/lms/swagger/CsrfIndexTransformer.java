package gd.fintech.lms.swagger;

import java.io.IOException;
import java.io.InputStream;

import org.springdoc.core.properties.SwaggerUiConfigParameters;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.webmvc.ui.SwaggerIndexPageTransformer;
import org.springdoc.webmvc.ui.SwaggerWelcomeCommon;

import gd.fintech.lms.common.CsrfToken;

// Swagger UI에서 보내는 저장, 삭제 요청에 현재 세션의 토큰 추가
// springdoc의 기본 CSRF 설정은 쿠키나 브라우저 저장소의 토큰만 지원하므로 /csrfToken에서 조회함
class CsrfIndexTransformer extends SwaggerIndexPageTransformer {
	private static final String POSITION = "presets: [";
	private static final String INTERCEPTOR = """
			requestInterceptor: async (request) => {
			      if (new URL(request.url, location.href).origin === location.origin) {
			        request.headers['X-Requested-With'] = 'XMLHttpRequest';
			        if (!/^(GET|HEAD|OPTIONS)$/i.test(request.method || 'GET')) {
			          const response = await fetch(new URL('../csrfToken', location.href), { cache: 'no-store', credentials: 'same-origin' });
			          request.headers['%s'] = (await response.json()).token;
			        }
			      }
			      return request;
			    },
			""".formatted(CsrfToken.HEADER);
	
	CsrfIndexTransformer(SwaggerUiConfigProperties config, SwaggerUiOAuthProperties oauth, SwaggerWelcomeCommon welcome, ObjectMapperProvider objectMapperProvider) {
		super(config, oauth, welcome, objectMapperProvider);
	}
	
	@Override
	protected String defaultTransformations(SwaggerUiConfigParameters parameters, InputStream inputStream) throws IOException {
		String script = super.defaultTransformations(parameters, inputStream);
		if (!script.contains(POSITION)) {
			throw new IllegalStateException("Swagger UI 초기화 스크립트의 형식이 바뀌어 토큰 설정을 추가할 수 없습니다.");
		}
		return script.replace(POSITION, INTERCEPTOR + "    " + POSITION);
	}
}
