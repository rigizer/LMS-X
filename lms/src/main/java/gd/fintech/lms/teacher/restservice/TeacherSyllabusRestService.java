package gd.fintech.lms.teacher.restservice;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.teacher.restmapper.TeacherSyllabusRestMapper;

@Service
@RequiredArgsConstructor
public class TeacherSyllabusRestService {
	private final TeacherSyllabusRestMapper teacherSyllabusRestMapper;
	
	// 강의 계획서 첨부파일 다운로드 횟수 증가
	public int updateTeacherSyllabusCountUp(String uuid, int lectureNo) {
		Access.changed(teacherSyllabusRestMapper.updateTeacherSyllabusCountUp(uuid, lectureNo));
		
		return teacherSyllabusRestMapper.selectTeacherSyllabusCountUp(uuid);
		
	}
}
