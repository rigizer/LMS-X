package gd.fintech.lms.restcontroller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.restservice.LoginRestService;

@RestController
public class LoginRestController {
	@Autowired private LoginRestService loginRestService;
	@PostMapping("/login/stateCheck")
	public String loginStateCheck(@RequestParam(name="accountId") String accountId,
								  @RequestParam(name="accountPw") String accountPw,
								  @RequestParam(name="accountLevel") int accountLevel,
								  HttpServletRequest request) {
		return loginRestService.CheckAccountState(accountId, accountPw, accountLevel, request.getRemoteAddr());
	}

	//로그아웃
	@PostMapping("/auth/Restlogout")
	public void logout(HttpSession session) {
		// session데이터 삭제
		session.invalidate(); 
	}
}
