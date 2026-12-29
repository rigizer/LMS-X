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

@WebFilter(urlPatterns = "/auth/admin/*")
public class LoginAdminFilter implements Filter {
	
	private static final Logger log = LoggerFactory.getLogger(LoginAdminFilter.class);

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		
		
		//System.out.println("Debug: LoginAdminFilter 실행");
		log.debug("LoginAdminFilter 실행");
		HttpSession session = ((HttpServletRequest) request).getSession();

		// 권한실패
		if (!Integer.valueOf(4).equals(session.getAttribute("loginLevel"))) {
			((HttpServletResponse) response).sendRedirect(((HttpServletRequest) request).getContextPath() + "/");

			return;
		}
		chain.doFilter(request, response);
	}
}
