package gd.fintech.lms;

import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.Lifecycle;
import org.apache.catalina.WebResourceRoot.ResourceSetType;
import org.springframework.boot.system.ApplicationHome;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// java -jar lms.jar로 실행할 때 JSP와 정적 파일을 jar 안에서 찾도록 설정
// Spring Boot는 라이브러리 jar의 META-INF/resources만 톰캣에 연결하므로, 실행한 jar 자신은 직접 연결해야 함
@Configuration
public class JarWebappConfig {
	
	@Bean
	public WebServerFactoryCustomizer<TomcatServletWebServerFactory> jarWebappCustomizer() {
		// IDE나 spring-boot:run으로 실행하면 폴더이므로 기본 동작(src/main/webapp)을 사용
		File jar = new ApplicationHome(LmsApplication.class).getSource();
		
		return factory -> {
			if (jar == null || !jar.isFile()) {
				return;
			}
			factory.addContextLifecycleListeners(event -> {
				if (Lifecycle.CONFIGURE_START_EVENT.equals(event.getType())) {
					Context context = (Context) event.getLifecycle();
					context.getResources().createWebResourceSet(ResourceSetType.RESOURCE_JAR,
							"/", jar.getPath(), null, "/META-INF/resources");
				}
			});
		};
	}
}
