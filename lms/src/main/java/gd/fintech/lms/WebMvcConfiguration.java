package gd.fintech.lms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import gd.fintech.lms.common.PathUtil;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {
	
	@Autowired UserIntercepter userIntercepter;
	@Autowired PathUtil pathUtil;
	
	@Override
	public void addInterceptors (InterceptorRegistry registry) {
		registry.addInterceptor(userIntercepter).excludePathPatterns("/auth/*");
	}
	
	// 업로드 폴더를 먼저 찾고, 없으면 기본 이미지 등 앱에 포함된 파일을 사용
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/resource/**")
				.addResourceLocations("file:" + pathUtil.getUploadDir().getPath() + "/", "/resource/");
	}
}
