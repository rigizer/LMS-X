package gd.fintech.lms.swagger;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.common.NoticeWriter;
import gd.fintech.lms.mapper.AccessMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// API 문서 화면과 문서 파일의 접근 제한 (라이브러리에 포함된 화면 파일 주소도 함께 확인)
@WebFilter(urlPatterns = {"/swagger-ui.html", "/swagger-ui/*", "/v3/*", "/webjars/*"})
public class SwaggerFilter implements Filter {
	@Autowired private AccessMapper accessMapper;
	
	@Value("${springdoc.api-docs.enabled}")
	private boolean enabled;
	
	// false로 바꾸면 로그인하지 않아도 문서를 볼 수 있음 (로컬 개발용)
	@Value("${lms.swagger.admin-only}")
	private boolean adminOnly;
	
	@Override
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain) throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest)servletRequest;
		HttpServletResponse response = (HttpServletResponse)servletResponse;
		
		if (!enabled) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		if (adminOnly && !isAdmin(request.getSession(false))) {
			NoticeWriter.write(request, response, new NoticeException(HttpStatus.FORBIDDEN, "관리자로 로그인한 뒤 이용할 수 있습니다."));
			return;
		}
		chain.doFilter(request, response);
	}
	
	// 로그인한 뒤에 탈퇴, 휴면 처리된 관리자는 제외
	private boolean isAdmin(HttpSession session) {
		return session != null && Integer.valueOf(4).equals(session.getAttribute("loginLevel"))
				&& accessMapper.isActiveAccount((String)session.getAttribute("loginId"), 4);
	}
}
