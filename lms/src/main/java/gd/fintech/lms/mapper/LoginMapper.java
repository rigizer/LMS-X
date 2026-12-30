package gd.fintech.lms.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Mapper;

import gd.fintech.lms.vo.Account;
import gd.fintech.lms.vo.Admin;
import gd.fintech.lms.vo.LoginLog;
import gd.fintech.lms.vo.Manager;
import gd.fintech.lms.vo.Student;
import gd.fintech.lms.vo.Teacher;

@Mapper
public interface LoginMapper {
	// 로그인 계정 조회
	public Account selectLoginAccount(String accountId);
	
	// 로그인 계정을 잠그고 조회
	public Account selectLoginAccountForUpdate(String accountId);
	
	// 기존 방식으로 저장된 비밀번호를 새 방식으로 변경
	public int updateAccountPwHash(@Param("accountId") String accountId, @Param("oldHash") String oldHash, @Param("newHash") String newHash);
	
	// 비밀번호 변경
	public int updateAccountPw(@Param("accountId") String accountId, @Param("accountPw") String accountPw);
	
	// 학생 이름 찾기
	public Student selectStudentName(String accountId);
	
	// 강사 이름 찾기
	public Teacher selectTeacherName(String accountId);
	
	// 운영자 이름 찾기
	public Manager selectManagerName(String accountId);
	
	// 관리자 이름 찾기
	public Admin selectAdminName(String accountId);
	
	// 로그인시 로그 기록 생성
	public int insertLoginLog(LoginLog loginLog);
	
	// 로그인시 이미지 조회
	public String selectLoginImage(String accountId);
	
	// 안읽은 수신 쪽지 개수
	public int selectNoteReceiveCount(String accountId);
	
	// 6개월 이상 로그인 하지 않은 계정 목록
	public List<String> selectDormantAccountIdList();
	
	// 휴면계정 전환
	public int updateDormantAccount(@Param("accountIdList") List<String> accountIdList);
}
