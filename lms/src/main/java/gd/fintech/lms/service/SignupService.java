package gd.fintech.lms.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.common.MemberRules;
import gd.fintech.lms.common.PasswordHasher;
import gd.fintech.lms.mapper.SignupMapper;
import gd.fintech.lms.vo.Account;
import gd.fintech.lms.vo.ManagerQueue;
import gd.fintech.lms.vo.StudentQueue;
import gd.fintech.lms.vo.TeacherQueue;

@Service
@Transactional
public class SignupService {
	@Autowired private SignupMapper signupMapper;
	@Autowired private PasswordHasher passwordHasher;
	
	// 학생 회원가입
	public void insertStudentAccount(Account account, StudentQueue studentQueue) {
		MemberRules.checkName(studentQueue.getStudentName());
		
		insertAccount(account, 1); 			// 계정테이블 추가
		signupMapper.insertStudentQueue(studentQueue); 	// 학생 대기테이블 추가
	}
	
	// 강사 회원가입
	public void insertTeacherAccount(Account account, TeacherQueue teacherQueue) {
		MemberRules.checkName(teacherQueue.getTeacherName());
		
		insertAccount(account, 2); 			// 계정 테이블 추가
		signupMapper.insertTeacherQueue(teacherQueue); 	// 강사 대기테이블 추가
	}
	
	// 운영자 회원가입
	public void insertManagerAccount(Account account, ManagerQueue managerQueue) {
		MemberRules.checkName(managerQueue.getManagerName());
		
		insertAccount(account, 3);			// 계정 테이블 추가
		signupMapper.insertManagerQueue(managerQueue); 	// 운영자 대기테이블 추가
	}
	
	// 계정 추가 (권한과 상태는 요청 값이 아니라 서버에서 정함)
	private void insertAccount(Account signupAccount, int accountLevel) {
		MemberRules.checkAccountId(signupAccount.getAccountId());
		MemberRules.checkPassword(signupAccount.getAccountPw());
		
		Account account = new Account();
		account.setAccountId(signupAccount.getAccountId());
		account.setAccountPw(passwordHasher.encode(signupAccount.getAccountPw()));
		account.setAccountLevel(accountLevel);
		account.setAccountState("대기");
		signupMapper.insertAccount(account);
	}
}
