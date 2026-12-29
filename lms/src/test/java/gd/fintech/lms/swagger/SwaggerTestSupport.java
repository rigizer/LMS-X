package gd.fintech.lms.swagger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import gd.fintech.lms.mapper.AccessMapper;
import gd.fintech.lms.service.ConnectorService;
import gd.fintech.lms.service.LoginService;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;

// 실제 서버를 띄워 필터까지 확인 (DB를 쓰는 부분만 대체)
@Import(SwaggerTestSupport.TestLogin.class)
abstract class SwaggerTestSupport {
	private static final String LEVEL = "X-Test-Level";
	
	@MockitoBean AccessMapper accessMapper;
	@MockitoBean ConnectorService connectorService;
	@MockitoBean LoginService loginService;
	@LocalServerPort int port;
	
	@BeforeEach
	void activeAccount() {
		Mockito.when(accessMapper.isActiveAccount(ArgumentMatchers.anyString(), ArgumentMatchers.anyInt())).thenReturn(true);
	}
	
	// level이 0이면 로그인하지 않은 요청
	HttpResponse<String> get(String path, int level, String... headers) throws IOException, InterruptedException {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/lms" + path));
		if (level > 0) {
			request.header(LEVEL, String.valueOf(level));
		}
		if (headers.length > 0) {
			request.headers(headers);
		}
		return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
	}
	
	@TestConfiguration
	static class TestLogin {
		@Bean
		FilterRegistrationBean<Filter> testLoginFilter() {
			FilterRegistrationBean<Filter> bean = new FilterRegistrationBean<>((request, response, chain) -> {
				HttpServletRequest http = (HttpServletRequest)request;
				if (http.getHeader(LEVEL) != null) {
					http.getSession().setAttribute("loginId", "tester");
					http.getSession().setAttribute("loginLevel", Integer.valueOf(http.getHeader(LEVEL)));
				}
				chain.doFilter(request, response);
			});
			bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
			return bean;
		}
	}
}
