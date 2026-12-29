package gd.fintech.lms;

import java.io.IOException;



import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebFilter(urlPatterns = "/auth/*")
public class FirstLoginFilter implements Filter {
	private static final Logger log = LoggerFactory.getLogger(FirstLoginFilter.class);
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		// System.out.println("Debug:FirstLoginFilter 실행");
		log.debug("FirstLoginFilter 실행");
		HttpSession session = ((HttpServletRequest) request).getSession();
		// 로그인 실패
		if (session.getAttribute("loginId") == null) {
			((HttpServletResponse) response).sendRedirect(((HttpServletRequest) request).getContextPath() + "/");

			return;
		}
		
		chain.doFilter(request, response);
	}
}
