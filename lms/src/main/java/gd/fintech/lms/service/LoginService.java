package gd.fintech.lms.service;

import gd.fintech.lms.common.LoginAttemptLimiter;
import gd.fintech.lms.common.PasswordHasher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.mapper.LoginMapper;
import gd.fintech.lms.vo.Account;
import gd.fintech.lms.vo.Admin;
import gd.fintech.lms.vo.LoginLog;
import gd.fintech.lms.vo.Manager;
import gd.fintech.lms.vo.Student;
import gd.fintech.lms.vo.Teacher;

@Service
@Transactional
public class LoginService {
	@Autowired private LoginMapper loginMapper;
	@Autowired private PasswordHasher passwordHasher;
	@Autowired private LoginAttemptLimiter loginAttemptLimiter;
	
	// 로그인 체크 (아이디, 비밀번호, 권한이 모두 맞으면 상태를 포함한 계정 정보, 아니면 null)
	// 같은 계정이나 IP에서 실패가 반복되면 일정 시간 동안 비밀번호를 확인하지 않고 실패로 처리
	public Account getLoginCheck(Account account, String ip) {
		if ( loginAttemptLimiter.isBlocked(account.getAccountId(), ip) ) {
			return null;
		}
		Account loginAccount = findLoginAccount(account);
		if ( loginAccount == null ) {
			loginAttemptLimiter.fail(account.getAccountId(), ip);
		} else {
			loginAttemptLimiter.success(account.getAccountId(), ip);
		}
		return loginAccount;
	}
	
	private Account findLoginAccount(Account account) {
		Account loginAccount = loginMapper.selectLoginAccount(account.getAccountId());
		String storedHash = loginAccount == null ? null : loginAccount.getAccountPw();
		
		if ( !passwordHasher.matches(account.getAccountPw(), storedHash)
				|| loginAccount.getAccountLevel() != account.getAccountLevel() ) {
			return null;
		}
		// 기존 방식으로 저장된 비밀번호는 로그인에 성공했을 때 새 방식으로 저장
		if ( passwordHasher.needsUpgrade(account.getAccountPw(), storedHash) ) {
			loginMapper.updateAccountPwHash(loginAccount.getAccountId(), storedHash, passwordHasher.encode(account.getAccountPw()));
		}
		loginAccount.setAccountPw(null);
		return loginAccount;
	}
	
	// 로그인한 사용자의 현재 비밀번호 확인
	public boolean checkPassword(String accountId, String accountPw, String ip) {
		if ( loginAttemptLimiter.isBlocked(accountId, ip) ) {
			return false;
		}
		Account account = loginMapper.selectLoginAccount(accountId);
		boolean matched = passwordHasher.matches(accountPw, account == null ? null : account.getAccountPw());
		if ( matched ) {
			loginAttemptLimiter.success(accountId, ip);
		} else {
			loginAttemptLimiter.fail(accountId, ip);
		}
		return matched;
	}
	
	// 비밀번호 변경
	public int updatePassword(String accountId, String accountPw) {
		return loginMapper.updateAccountPw(accountId, passwordHasher.encode(accountPw));
	}
	
	// 학생 이름 찾기
	public Student getStudentName(String accountId) {
		
		return loginMapper.selectStudentName(accountId);
	}
	
	// 강사 이름 찾기
	public Teacher getTeacherName(String accountId) {
		
		return loginMapper.selectTeacherName(accountId);
	}
	
	// 운영자 이름 찾기
	public Manager getManagerName(String accountId) {
		
		return loginMapper.selectManagerName(accountId);
	}
	
	// 관리자 이름 찾기
	public Admin getAdminName(String accountId) {
		
		return loginMapper.selectAdminName(accountId);
	}
	
	// 로그인시 로그인 기록 생성
	public int insertLoginLog(LoginLog loginLog) {
		return loginMapper.insertLoginLog(loginLog);
	}
	
	// 로그인시 이미지 조회
	public String getLoginImage(String accountId) {
		return loginMapper.selectLoginImage(accountId);
	}
	
	// 안읽은 수신 쪽지 개수
	public int selectNoteReceiveCount(String accountId) {
		return loginMapper.selectNoteReceiveCount(accountId);
	}
	
	// 6개월 이상 로그인 하지 않은 계정에 대해 휴면계정 전환
	public int updateDormantAccount() {
		return loginMapper.updateDormantAccount();
	}
}
