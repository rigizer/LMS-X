package gd.fintech.lms.student.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.student.mapper.StudentSyllabusMapper;
import gd.fintech.lms.vo.Syllabus;

//학생 강의계획서 서비스
@Service
@Transactional
@RequiredArgsConstructor
public class StudentSyllabusService {
	private final StudentSyllabusMapper studentSyllabusMapper;
	
	// 학생이 강의 계획서를 확인
	public Syllabus getStudentSyllabus(int lectureNo) {
		return studentSyllabusMapper.selectStudentSyllabusOne(lectureNo);
	}
}
