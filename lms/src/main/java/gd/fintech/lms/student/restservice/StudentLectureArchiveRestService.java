package gd.fintech.lms.student.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.student.restmapper.StudentLectureArchiveRestMapper;

@Service
// 횟수 증가가 강좌 자료 행을 잠그지 않도록 READ_COMMITTED로 실행
@Transactional(isolation = Isolation.READ_COMMITTED)
@RequiredArgsConstructor
public class StudentLectureArchiveRestService {
	private final StudentLectureArchiveRestMapper studentLectureArchiveRestMapper;
	// 강좌 자료실 첨부파일 다운로드 횟수 증가
	public int updateLectureArchiveFileCount(String uuid, String accountId) {
		Access.changed(studentLectureArchiveRestMapper.updateLectureArchiveFileCount(uuid, accountId));
		return studentLectureArchiveRestMapper.selectLectureArchiveFileCount(uuid);
	}
}
