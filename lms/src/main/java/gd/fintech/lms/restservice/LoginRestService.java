package gd.fintech.lms.restservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.service.LoginService;
import gd.fintech.lms.vo.Account;

@Service
@Transactional
public class LoginRestService {
	@Autowired private LoginService loginService;
	
	public String CheckAccountState(String accountId ,String accountPw, int accountLevel, String ip) {
		Account account = new Account();
		account.setAccountId(accountId);
		account.setAccountPw(accountPw);
		account.setAccountLevel(accountLevel);
		
		// 로그인 정보가 없으면 none
		Account loginAccount = loginService.getLoginCheck(account, ip);
		String accountStateCheck = loginAccount == null ? "none" : loginAccount.getAccountState();
		
		// 상태가 대기인 경우
		if (accountStateCheck.equals("대기")) {
			accountStateCheck = "wait";
			 
		}
		// 상태가 탈퇴인 경우
		if (accountStateCheck.equals("탈퇴")) {
			accountStateCheck = "secession";
			
		}
		// 상태가 활성화인 경우
		if (accountStateCheck.equals("활성화")) { 
			accountStateCheck = "active";
		}
		// 상태가 휴면인 경우
		if (accountStateCheck.equals("휴면")) {
			accountStateCheck = "dormant";
		}
		return accountStateCheck;
	}
}
