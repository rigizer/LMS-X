package gd.fintech.lms.restcontroller;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.restservice.PwUpdateRestService;

@RestController
public class PwUpdateRestController {
	private static final String PW_CHECKED_AT = "pwCheckedAt";
	private static final long PW_CHECK_VALID_MILLIS = 60_000;
	
	@Autowired private PwUpdateRestService pwUpdateRestService;
	
	// 비밀번호로 계정 찾기
	@GetMapping("/auth/pwUpdate/selectPw/{accountPw}") 
	public String selectAccount(HttpSession session, HttpServletRequest request, @PathVariable(name="accountPw") String accountPw) {
		
		String accountId = (String)session.getAttribute("loginId");
		
		String checked = pwUpdateRestService.selectAccount(accountId, accountPw, request.getRemoteAddr());
		
		// 비밀번호를 바로 변경할 수 있도록 확인한 시각을 기억
		if ("true".equals(checked)) {
			session.setAttribute(PW_CHECKED_AT, System.currentTimeMillis());
		} else {
			session.removeAttribute(PW_CHECKED_AT);
		}
		return checked;
	}
	
	@GetMapping("/auth/pwUpdate/updatePw/{accountPw}")
	public void updateAccountPw(HttpSession session, @PathVariable(name="accountPw") String accountPw) {
		
		String accountId = (String)session.getAttribute("loginId");
		
		// 현재 비밀번호를 확인한 직후에만 한 번 변경 가능
		Object checkedAt = session.getAttribute(PW_CHECKED_AT);
		session.removeAttribute(PW_CHECKED_AT);
		if (!(checkedAt instanceof Long time) || System.currentTimeMillis() - time > PW_CHECK_VALID_MILLIS) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}
		
		pwUpdateRestService.updateAccount(accountId, accountPw);
	}
}
