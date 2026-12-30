package gd.fintech.lms.student.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.mapper.LoginMapper;
import gd.fintech.lms.student.mapper.StudentLectureMapper;
import gd.fintech.lms.vo.ClassRegistration;
import gd.fintech.lms.vo.ClassRegistrationCancel;
import gd.fintech.lms.vo.Lecture;
import gd.fintech.lms.vo.LectureAndClassRegistrationAndSubject;
import gd.fintech.lms.vo.LectureAndClassRegistrationAndSubjectAndTextbookAndClassroom;

// 학생 강좌 서비스
@Service
@Transactional
@RequiredArgsConstructor
public class StudentLectureService {
	private final StudentLectureMapper studentLectureMapper;
	private final LoginMapper loginMapper;
	
	// 학생 : 자신이 수강중인 강좌 목록
	public List<LectureAndClassRegistrationAndSubject> selectStudentClassListByPage(Map<String, Object> map){
		return studentLectureMapper.selectStudentClassListByPage(map);
	}
	// 자신이 수강중인 강좌 개수
	public int selectStudentClassListEndPage(String studentId) {
		return studentLectureMapper.selectStudentClassListCount(studentId);
	}
	
	// 자신이 수강중인 강좌 상세보기
	public LectureAndClassRegistrationAndSubjectAndTextbookAndClassroom selectStudentClassOne(Map<String, Object> map) {
		return Access.found(studentLectureMapper.selectStudentClassOne(map));
	}
	
	// 수강중인 강좌의 후기(별점, 리뷰)를 수정하기
	public void updateStudentClassReview(ClassRegistration classRegistration) {
		Access.changed(studentLectureMapper.updateStudentClassReview(classRegistration));
	}
	
	// 학생이 수강 신청 가능한 강좌 목록
	public List<Lecture> selectStudentLectureListByPage(Map<String, Object> map){
		return studentLectureMapper.selectStudentLectureListByPage(map);
	}
	// 학생이 수강 신청 가능한 강좌 개수
	public int selectStudentLectureListEndPage(){
		return studentLectureMapper.selectStudentLectureListCount();		
	}
	// 수강 신청
	// 강좌의 신청 내역을 범위로 잠그면 다른 학생의 신청과 교착 상태가 되므로 READ_COMMITTED로 실행
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void insertRegistrationClass(ClassRegistration classRegistration) {
		// 같은 학생의 중복 신청은 계정을 잠가 차례로 처리
		Access.found(loginMapper.selectLoginAccountForUpdate(classRegistration.getAccountId()));
		// 신청 기간이 지났거나 이미 신청한 강좌이면 추가되지 않음
		if (studentLectureMapper.insertClassRegistration(classRegistration) == 0) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "신청할 수 없는 강좌입니다.");
		}
	}
	
	// 수강 신청 취소
	public void updateClassRegistrationState(ClassRegistrationCancel classRegistrationCancel, String accountId) {
		Access.changed(studentLectureMapper.updateClassRegistrationState(classRegistrationCancel.getClassRegistrationNo(), accountId));
		studentLectureMapper.insertClassRegistrationCancel(classRegistrationCancel);
	}
}
