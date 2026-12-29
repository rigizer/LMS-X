package gd.fintech.lms.student.restservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.student.restmapper.StudentLectureArchiveRestMapper;

@Service
@Transactional
public class StudentLectureArchiveRestService {
	@Autowired StudentLectureArchiveRestMapper studentLectureArchiveRestMapper;
	// 강좌 자료실 첨부파일 다운로드 횟수 증가
	public int updateLectureArchiveFileCount(String uuid, String accountId) {
		Access.changed(studentLectureArchiveRestMapper.updateLectureArchiveFileCount(uuid, accountId));
		return studentLectureArchiveRestMapper.selectLectureArchiveFileCount(uuid);
	}
}
