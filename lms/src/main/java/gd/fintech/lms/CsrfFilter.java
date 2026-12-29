package gd.fintech.lms;

import java.io.IOException;
import java.util.Set;

import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import gd.fintech.lms.common.CsrfToken;
import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.common.NoticeWriter;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// 조회가 아닌 모든 요청의 토큰 확인
// 로그인 필터(@WebFilter)보다 먼저 실행하여 로그인이 만료된 경우에도 이유를 안내함
@Component
@Order(0)
public class CsrfFilter implements Filter {
	private static final Set<String> READ_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");
	
	@Override
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain) throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest)servletRequest;
		HttpServletResponse response = (HttpServletResponse)servletResponse;
		
		if (!READ_METHODS.contains(request.getMethod())) {
			try {
				check(request);
			} catch (NoticeException e) {
				NoticeWriter.write(request, response, e);
				return;
			}
		}
		chain.doFilter(request, response);
	}
	
	private void check(HttpServletRequest request) throws IOException, ServletException {
		HttpSession session = request.getSession(false);
		boolean isLogin = session != null && session.getAttribute("loginId") != null;
		boolean isMultipart = request.getContentType() != null && request.getContentType().toLowerCase().startsWith("multipart/");
		
		// 로그인하지 않은 요청은 첨부파일을 읽기 전에 중단
		if (!isLogin && (isMultipart || request.getServletPath().startsWith("/auth/"))) {
			throw new NoticeException(HttpStatus.FORBIDDEN, "로그인 시간이 만료되었습니다. 새 탭에서 로그인한 뒤 이 화면에서 다시 시도해 주세요.");
		}
		
		String token = request.getHeader(CsrfToken.HEADER);
		if (token == null) {
			token = request.getParameter(CsrfToken.PARAMETER);
		}
		if (token == null && isMultipart) {
			checkUploadSize(request);
		}
		if (!CsrfToken.matches(session, token)) {
			throw new NoticeException(HttpStatus.FORBIDDEN, "화면이 오래되어 요청을 처리하지 못했습니다. 다시 시도해 주세요. 계속되면 화면을 새로고침해 주세요.");
		}
	}
	
	// 용량을 넘은 첨부파일은 토큰도 읽을 수 없으므로 용량 초과로 안내
	private void checkUploadSize(HttpServletRequest request) throws IOException, ServletException {
		try {
			request.getParts();
		} catch (IllegalStateException e) {
			throw new NoticeException(HttpStatus.CONTENT_TOO_LARGE, "첨부파일의 용량이 너무 큽니다.");
		}
	}
}
