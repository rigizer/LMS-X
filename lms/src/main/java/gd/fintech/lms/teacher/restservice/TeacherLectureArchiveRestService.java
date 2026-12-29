package gd.fintech.lms.teacher.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.teacher.restmapper.TeacherLectureArchiveRestMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class TeacherLectureArchiveRestService {
	private final TeacherLectureArchiveRestMapper teacherLectureArchiveRestMapper;
	private final FileStore fileStore;
	
	
	// 강좌 자료실 첨부파일 다운로드 횟수 증가
	public int updateLectureArchiveFileCount(String uuid, int lectureNo) {
		Access.changed(teacherLectureArchiveRestMapper.updateLectureArchiveFileCount(uuid, lectureNo));
		
		return teacherLectureArchiveRestMapper.selectLectureArchiveFileCount(uuid);
	}
	
	// 강좌 자료실 첨부파일 단일 삭제
	public int deleteArchiveFileOne(String uuid, int lectureNo) {
		int rows = teacherLectureArchiveRestMapper.deleteArchiveFileOne(uuid, lectureNo);
		Access.changed(rows);
		fileStore.delete("archiveFile", uuid);
		return rows;
	}
}
