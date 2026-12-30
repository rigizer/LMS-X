package gd.fintech.lms.teacher.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.teacher.restmapper.TeacherLectureArchiveRestMapper;

@Service
// 횟수 증가가 강좌 자료 행을 잠그지 않도록 READ_COMMITTED로 실행
@Transactional(isolation = Isolation.READ_COMMITTED)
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
		// 자료 삭제와 같은 순서로 자료를 먼저 잠금
		// 한 문장으로 합치면 잠금을 기다리는 사이 바뀐 행에서 1020 오류가 나므로 번호를 따로 조회
		int archiveNo = Access.found(teacherLectureArchiveRestMapper.selectLectureArchiveNoByFile(uuid));
		Access.found(teacherLectureArchiveRestMapper.selectLectureArchiveNoForUpdate(archiveNo, lectureNo));
		int rows = teacherLectureArchiveRestMapper.deleteArchiveFileOne(uuid, lectureNo);
		Access.changed(rows);
		fileStore.delete("archiveFile", uuid);
		return rows;
	}
}
