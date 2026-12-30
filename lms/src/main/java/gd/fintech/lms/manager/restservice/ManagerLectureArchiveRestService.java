package gd.fintech.lms.manager.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.manager.restmapper.ManagerLectureArchiveRestMapper;

@Service
@RequiredArgsConstructor
public class ManagerLectureArchiveRestService {
	private final ManagerLectureArchiveRestMapper managerLectureArchiveRestMapper;
	
	// 강좌 자료실 첨부파일 다운로드 횟수 증가
	// 증가와 조회 사이에 파일이 삭제되지 않도록 한 트랜잭션으로 실행
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public int updateLectureArchiveFileCount(String lectureArchiveFileUuid) {
		Access.changed(managerLectureArchiveRestMapper.updateLectureArchiveFileCount(lectureArchiveFileUuid));
		return managerLectureArchiveRestMapper.selectLectureArchiveFileCount(lectureArchiveFileUuid);
	}
}
