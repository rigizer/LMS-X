package gd.fintech.lms.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.service.LoginService;
import gd.fintech.lms.vo.Account;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
@RequiredArgsConstructor
public class LoginRestService {
	private final LoginService loginService;
	
	public String CheckAccountState(String accountId ,String accountPw, int accountLevel, String ip) {
		Account account = new Account();
		account.setAccountId(accountId);
		account.setAccountPw(accountPw);
		account.setAccountLevel(accountLevel);
		
		// 로그인 정보가 없으면 none
		Account loginAccount = loginService.getLoginCheck(account, ip);
		if (loginAccount == null) {
			return "none";
		}
		return switch (loginAccount.getAccountState()) {
			case "대기" -> "wait";
			case "탈퇴" -> "secession";
			case "활성화" -> "active";
			case "휴면" -> "dormant";
			case String state -> state;
		};
	}
}
