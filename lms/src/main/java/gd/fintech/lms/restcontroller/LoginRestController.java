package gd.fintech.lms.restcontroller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.restservice.LoginRestService;

@RestController
public class LoginRestController {
	@Autowired private LoginRestService loginRestService;
	@GetMapping("/login/stateCheck/{accountId}/{accountPw}/{accountLevel}")
	public String loginStateCheck(@PathVariable(name="accountId") String accountId,
								  @PathVariable(name="accountPw") String accountPw,
								  @PathVariable(name="accountLevel") int accountLevel,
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
