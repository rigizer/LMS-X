package gd.fintech.lms.student.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.student.restmapper.StudentSyllabusRestMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentSyllabusRestService {
	private final StudentSyllabusRestMapper StudentSyllabusRestMapper;
	
	// 강의 계획서 게시판 첨부파일 다운로드 횟수 증가
	public int updateSyllabusFileCount(String syllabusFileUuid, String accountId) {
		
		Access.changed(StudentSyllabusRestMapper.updateStudentSyllabusFileCount(syllabusFileUuid, accountId));
		
		return StudentSyllabusRestMapper.selectStudentSyllabusFileCount(syllabusFileUuid);
	}
}
