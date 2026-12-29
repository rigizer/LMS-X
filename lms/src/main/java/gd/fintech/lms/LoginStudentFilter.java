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

@WebFilter(urlPatterns = "/auth/student/*")
public class LoginStudentFilter implements Filter {
	
	private static final Logger log = LoggerFactory.getLogger(LoginStudentFilter.class);

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		//System.out.println("Debug: LoginStudentFilter 실행");
		log.debug("LoginStudentFilter 실행");
		HttpSession session = ((HttpServletRequest) request).getSession();

		//권한실패
		if (!Integer.valueOf(1).equals(session.getAttribute("loginLevel"))) {
			
			((HttpServletResponse) response).sendRedirect(((HttpServletRequest) request).getContextPath() + "/");

			return;
		}

		chain.doFilter(request, response);
	}
}
