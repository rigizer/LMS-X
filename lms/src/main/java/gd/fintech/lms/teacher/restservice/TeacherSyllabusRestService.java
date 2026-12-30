package gd.fintech.lms.teacher.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.teacher.restmapper.TeacherSyllabusRestMapper;

@Service
@RequiredArgsConstructor
public class TeacherSyllabusRestService {
	private final TeacherSyllabusRestMapper teacherSyllabusRestMapper;
	
	// 강의 계획서 첨부파일 다운로드 횟수 증가
	// 증가와 조회 사이에 파일이 삭제되지 않도록 한 트랜잭션으로 실행
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public int updateTeacherSyllabusCountUp(String uuid, int lectureNo) {
		Access.changed(teacherSyllabusRestMapper.updateTeacherSyllabusCountUp(uuid, lectureNo));
		
		return teacherSyllabusRestMapper.selectTeacherSyllabusCountUp(uuid);
		
	}
}
