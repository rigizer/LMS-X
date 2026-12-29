package gd.fintech.lms.restservice;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.restmapper.SignupRestMapper;
import gd.fintech.lms.vo.Address;

@Service
@Transactional
@RequiredArgsConstructor
public class SignupRestService {
	private final SignupRestMapper signupRestMapper;
	
	// 아이디 중복검사
	public String checkAccountId(String accountId) {
		// 아이디가 없으면 true, 있으면 false
		return String.valueOf(signupRestMapper.selectAccountId(accountId) == null);
	}
	
	// 이메일 중복검사
	public String checkEmail(String email) {
		// 회원과 승인 대기 정보에 모두 없으면 true
		boolean isUsable = signupRestMapper.selectStudentEmail(email) == null && signupRestMapper.selectStudentQueueEmail(email) == null
				&& signupRestMapper.selectTeacherEmail(email) == null && signupRestMapper.selectTeacherQueueEmail(email) == null
				&& signupRestMapper.selectManagerEmail(email) == null && signupRestMapper.selectManagerQueueEmail(email) == null
				&& signupRestMapper.selectAdminEmail(email) == null;
		return String.valueOf(isUsable);
	}
	
	// 주소 검색
	public List<Address> getAddress(Address address){
		return signupRestMapper.selectAddress(address);
	}
}
