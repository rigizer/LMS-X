package gd.fintech.lms.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.LoginSessions;
import gd.fintech.lms.restservice.PwUpdateRestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
public class PwUpdateRestController {
	@Autowired private PwUpdateRestService pwUpdateRestService;
	@Autowired private LoginSessions loginSessions;
	
	// 비밀번호 변경 (현재 비밀번호가 다르면 false)
	@PostMapping("/auth/pwUpdate/updatePw")
	public boolean updateAccountPw(HttpSession session, HttpServletRequest request,
			@RequestParam(name = "nowPw") String nowPw,
			@RequestParam(name = "nextPw") String nextPw) {
		String accountId = (String)session.getAttribute("loginId");
		
		if (!pwUpdateRestService.updatePassword(accountId, nowPw, nextPw, request.getRemoteAddr())) {
			return false;
		}
		// 다른 곳의 로그인은 끊고 현재 세션은 번호만 변경
		loginSessions.closeOthers(accountId, session);
		request.changeSessionId();
		return true;
	}
}
