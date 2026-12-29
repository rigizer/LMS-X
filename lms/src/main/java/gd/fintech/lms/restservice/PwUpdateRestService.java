package gd.fintech.lms.restservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.service.LoginService;

@Service
@Transactional
public class PwUpdateRestService {
	@Autowired private LoginService loginService;
	
	// 현재 비밀번호 확인, 맞으면 true 아니면 false
	public String selectAccount(String accountId, String accountPw, String ip) {
		return loginService.checkPassword(accountId, accountPw, ip) ? "true" : "false";
	}
	
	// 비밀번호 수정
	public int updateAccount(String accountId, String accountPw) { 
		return loginService.updatePassword(accountId, accountPw);
	}
}
