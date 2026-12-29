package gd.fintech.lms.teacher.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.teacher.mapper.TeacherSyllabusMapper;
import gd.fintech.lms.vo.Syllabus;
import gd.fintech.lms.vo.SyllabusForm;

@Service
@Transactional
public class TeacherSyllabusService {
	@Autowired private TeacherSyllabusMapper teacherSyllabusMapper;
	@Autowired private FileStore fileStore;
	
	// 강의계획서 상세보기
	public Syllabus selectSyllabusOne(int lectureNo) {
		return teacherSyllabusMapper.selectTeacherSyllabusOne(lectureNo);
	}
	
	// 첨부파일 등록
	public void insertTeacherSyllabus(SyllabusForm syllabusForm) {
		if (syllabusForm.getSyllabusFileList() == null) {
			return;
		}
		for (MultipartFile mf : syllabusForm.getSyllabusFileList()) {
			if (FileStore.isEmpty(mf)) {
				continue;
			}
			FileStore.StoredFile storedFile = fileStore.save("syllabusFile", mf);
			
			Syllabus s = new Syllabus();
			s.setLectureNo(syllabusForm.getLectureNo());
			s.setSyllabusFileUuid(storedFile.uuid());
			s.setSyllabusFileOriginal(storedFile.original());
			s.setSyllabusFileSize(storedFile.size());
			s.setSyllabusFileType(storedFile.type());
			teacherSyllabusMapper.insertTeacherSyllabus(s);
		}
	}
	
	// 파일 삭제
	public void deleteTeacherSyllabus(int lectureNo) {
		// 데이터베이스의 첨부파일 목록 삭제
		List<String> teacherSyllabusFileList = teacherSyllabusMapper.selectTeacherSyllabusFileList(lectureNo);
		teacherSyllabusMapper.delteTeacherSyllabus(lectureNo);
		
		// 실제 파일 삭제
		for (String s : teacherSyllabusFileList) {
			fileStore.delete("syllabusFile", s);
		}
	}
}
