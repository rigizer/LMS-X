package gd.fintech.lms.restservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.common.MemberRules;
import gd.fintech.lms.service.LoginService;

@Service
@Transactional
public class PwUpdateRestService {
	@Autowired private LoginService loginService;
	
	// 현재 비밀번호가 맞을 때만 새 비밀번호로 변경
	public boolean updatePassword(String accountId, String nowPw, String nextPw, String ip) {
		MemberRules.checkPassword(nextPw);
		
		if (!loginService.checkPassword(accountId, nowPw, ip)) {
			return false;
		}
		return loginService.updatePassword(accountId, nextPw) == 1;
	}
}
