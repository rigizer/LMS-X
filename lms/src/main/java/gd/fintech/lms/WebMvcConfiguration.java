package gd.fintech.lms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.UrlHandlerFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import gd.fintech.lms.common.PathUtil;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {
	
	@Autowired AccessInterceptor accessInterceptor;
	@Autowired DownloadInterceptor downloadInterceptor;
	@Autowired UserIntercepter userIntercepter;
	@Autowired PathUtil pathUtil;
	
	@Override
	public void addInterceptors (InterceptorRegistry registry) {
		registry.addInterceptor(accessInterceptor).addPathPatterns("/auth/**").excludePathPatterns("/auth/logout", "/auth/Restlogout");
		registry.addInterceptor(downloadInterceptor).addPathPatterns("/resource/**");
		registry.addInterceptor(userIntercepter).excludePathPatterns("/auth/*", "/csrfToken", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs*/**");
	}
	
	// 주소가 /로 끝나도 같은 화면으로 연결 (Spring 6부터 기본 지원이 없어짐)
	@Bean
	public UrlHandlerFilter trailingSlashFilter() {
		return UrlHandlerFilter.trailingSlashHandler("/**").wrapRequest().build();
	}
	
	// 업로드 폴더를 먼저 찾고, 없으면 기본 이미지 등 앱에 포함된 파일을 사용
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/resource/**")
				.addResourceLocations("file:" + pathUtil.getUploadDir().getPath() + "/", "/resource/");
	}
}
