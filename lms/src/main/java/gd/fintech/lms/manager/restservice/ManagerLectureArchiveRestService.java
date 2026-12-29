package gd.fintech.lms.manager.restservice;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.manager.restmapper.ManagerLectureArchiveRestMapper;

@Service
@RequiredArgsConstructor
public class ManagerLectureArchiveRestService {
	private final ManagerLectureArchiveRestMapper managerLectureArchiveRestMapper;
	
	// 강좌 자료실 첨부파일 다운로드 횟수 증가
	public int updateLectureArchiveFileCount(String lectureArchiveFileUuid) {
		Access.changed(managerLectureArchiveRestMapper.updateLectureArchiveFileCount(lectureArchiveFileUuid));
		return managerLectureArchiveRestMapper.selectLectureArchiveFileCount(lectureArchiveFileUuid);
	}
}
