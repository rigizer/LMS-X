package gd.fintech.lms;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import gd.fintech.lms.service.LoginService;

@Component
public class UserIntercepter implements HandlerInterceptor {
	@Autowired LoginService loginService;

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		return true;
	}

	
	@Override
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			@Nullable ModelAndView modelAndView) throws Exception {
		// 해당 계정의 안읽은 수신 쪽지 개수
		// 세션이 없으면 (로그인 전의 404 등) 응답이 끝난 뒤에 새로 만들지 않음
		HttpSession session = request.getSession(false);
		if (session == null) {
			return;
		}
		String accountId = (String) session.getAttribute("loginId");		
		int noteNotReadReceiveCount = loginService.selectNoteReceiveCount(accountId);
		session.setAttribute("noteNotReadReceiveCount", noteNotReadReceiveCount);
	}

}
