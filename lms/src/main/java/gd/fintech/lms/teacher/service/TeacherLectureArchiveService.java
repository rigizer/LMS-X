package gd.fintech.lms.teacher.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.teacher.mapper.TeacherLectureArchiveFileMapper;
import gd.fintech.lms.teacher.mapper.TeacherLectureArchiveMapper;
import gd.fintech.lms.vo.LectureArchive;
import gd.fintech.lms.vo.LectureArchiveFile;
import gd.fintech.lms.vo.LectureArchiveForm;

@Service
@Transactional
public class TeacherLectureArchiveService {
	@Autowired private TeacherLectureArchiveMapper teacherLectureArchiveMapper;
	@Autowired private TeacherLectureArchiveFileMapper teacherLectureArchiveFileMapper;
	@Autowired private FileStore fileStore;
	// Logger 사용
	private final Logger logger = LoggerFactory.getLogger(getClass());
	
	
	// 강좌 자료실 목록
	// 강좌 고유번호(lectureNo)
	public List<LectureArchive> getTeacherLectureArchiveListByPage(int lectureNo, int beginRow, int rowPerPage) {
		Map<String, Integer> map = new HashMap<String, Integer>();
		map.put("lectureNo", lectureNo);		// 강좌 고유번호
		map.put("beginRow", beginRow);			// 시작 데이터
		map.put("rowPerPage", rowPerPage);		// 한 페이지당 표시할 데이터 수
		
		List<LectureArchive> lectureArchiveList = teacherLectureArchiveMapper.selectTeacherLectureArchiveListByPage(map);
		
		// [Logger] 자료 목록(lectureArchiveList)
		logger.trace("lectureArchiveList[" + lectureArchiveList + "]");
		
		return lectureArchiveList;
	}
	
	// 자료실 총 데이터 수
	// 강좌 고유번호(lectureNo)
	public int getCountTeacherLectureArchive(int lectureNo) {
		return teacherLectureArchiveMapper.selectTeacherLectureArchiveListCount(lectureNo);
	}
	
	// 자료 조회
	// 자료 고유번호(lectureArchiveNo)
	public List<LectureArchive> selectTeacherLectureArchiveOne(int archiveNo, int lectureNo) {
		List<LectureArchive> lectureArchiveOne = teacherLectureArchiveMapper.selectTeacherLectureArchiveOne(archiveNo, lectureNo);
		
		return Access.found(lectureArchiveOne.isEmpty() ? null : lectureArchiveOne);
	}
	
	// 자료 조회 조회수 증가
	// 자료 고유번호(lectureArchiveNo)
	public void updateTeacherLectureArchiveCountUp(int archiveNo, int lectureNo) {
		Access.changed(teacherLectureArchiveMapper.updateTeacherLectureArchiveCountUp(archiveNo, lectureNo));
	}
	
	// 자료 입력
	// 자료 Form(LectureArchiveForm)
	public LectureArchive insertTeacherLectureArchive(LectureArchiveForm lectureArchiveForm) {
		LectureArchive lectureArchive = new LectureArchive();
		
		// lectureArchiveForm의 강좌 고유번호, 아이디, 작성자, 제목, 내용을 lectureArchive 객체에 넣어준다
		// 자바스크립트가 데이터베이스에 입력되는 것을 방지
		lectureArchive.setLectureNo(lectureArchiveForm.getLectureNo());
		lectureArchive.setAccountId(lectureArchiveForm.getAccountId());
		lectureArchive.setLectureArchiveWriter(lectureArchiveForm.getLectureArchiveWriter());
		lectureArchive.setLectureArchiveTitle(lectureArchiveForm.getLectureArchiveTitle().replaceAll("(?i)<script", "&lt;script"));
		lectureArchive.setLectureArchiveContent(lectureArchiveForm.getLectureArchiveContent().replaceAll("(?i)<script", "&lt;script"));
		
		// [Logger] 강좌 자료 입력 확인
		logger.trace("lectureArchive - " + lectureArchive);
		
		// Mapper를 통해 lectureArchive의 내용을 입력
		teacherLectureArchiveMapper.insertTeacherLectureArchive(lectureArchive);
		
		// 첨부파일 저장
		insertLectureArchiveFile(lectureArchive.getLectureArchiveNo(), lectureArchiveForm.getLectureArchiveFileList());
		
		// lectureArchiveNo를 반환하여 페이지를 이동할 수 있도록 한다
		return lectureArchive;
	}
	
	// 자료 수정
	// 자료 Form(LectureArchiveForm)
	public void updateTeacherLectureArchive(LectureArchiveForm lectureArchiveForm) {
		LectureArchive lectureArchive = new LectureArchive();
		
		// lectureArchiveForm의 자료 고유번호, 강좌 고유번호, 아이디, 작성자, 제목, 내용을 lectureArchive 객체에 넣어준다
		// 자바스크립트가 데이터베이스에 입력되는 것을 방지
		lectureArchive.setLectureArchiveNo(lectureArchiveForm.getLectureArchiveNo());
		lectureArchive.setLectureNo(lectureArchiveForm.getLectureNo());
		lectureArchive.setAccountId(lectureArchiveForm.getAccountId());
		lectureArchive.setLectureArchiveWriter(lectureArchiveForm.getLectureArchiveWriter());
		lectureArchive.setLectureArchiveTitle(lectureArchiveForm.getLectureArchiveTitle().replaceAll("(?i)<script", "&lt;script"));
		lectureArchive.setLectureArchiveContent(lectureArchiveForm.getLectureArchiveContent().replaceAll("(?i)<script", "&lt;script"));
		
		// [Logger] 강좌 자료 입력 확인
		logger.trace("lectureArchive - " + lectureArchive);
		
		// Mapper를 통해 lectureArchive의 내용을 수정
		Access.changed(teacherLectureArchiveMapper.updateTeacherLectureArchive(lectureArchive));
		
		// 첨부파일 저장
		insertLectureArchiveFile(lectureArchive.getLectureArchiveNo(), lectureArchiveForm.getLectureArchiveFileList());
	}
	
	// 첨부파일 저장과 정보 추가
	private void insertLectureArchiveFile(int lectureArchiveNo, List<MultipartFile> lectureArchiveFileList) {
		if (lectureArchiveFileList == null) {
			return;
		}
		for (MultipartFile mf : lectureArchiveFileList) {
			if (FileStore.isEmpty(mf)) {
				continue;
			}
			FileStore.StoredFile storedFile = fileStore.save("archiveFile", mf);
			
			LectureArchiveFile laf = new LectureArchiveFile();
			laf.setLectureArchiveNo(lectureArchiveNo);
			laf.setLectureArchiveFileUuid(storedFile.uuid());
			laf.setLectureArchiveFileOriginal(storedFile.original());
			laf.setLectureArchiveFileSize(storedFile.size());
			laf.setLectureArchiveFileType(storedFile.type());
			teacherLectureArchiveFileMapper.insertTeacherLectureArchiveFile(laf);
		}
	}
	
	// 자료 삭제
	public void deleteTeacherLectureArchive(int archiveNo, int lectureNo) {
		// 해당 강좌의 자료가 아니면 중단
		selectTeacherLectureArchiveOne(archiveNo, lectureNo);
		
		// 데이터베이스의 첨부파일 목록과 게시물 삭제
		List<String> teacherLectureArchiveFileList = teacherLectureArchiveFileMapper.selectTeacherLectureArchiveFileList(archiveNo);
		teacherLectureArchiveFileMapper.deleteTeacherLectureArchiveFileAll(archiveNo);
		Access.changed(teacherLectureArchiveMapper.deleteTeacherLectureArchive(archiveNo, lectureNo));
		
		// 실제 파일 삭제
		for (String s: teacherLectureArchiveFileList) {
			fileStore.delete("archiveFile", s);
		}
	}
}
