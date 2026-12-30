package gd.fintech.lms.manager.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.manager.mapper.ManagerLectureArchiveFileMapper;
import gd.fintech.lms.manager.mapper.ManagerLectureArchiveMapper;
import gd.fintech.lms.vo.LectureArchive;

@Service
@RequiredArgsConstructor
public class ManagerLectureArchiveService {
	private final ManagerLectureArchiveMapper managerLectureArchiveMapper;
	private final ManagerLectureArchiveFileMapper managerLectureArchiveFileMapper;
	private final FileStore fileStore;
	
	// 자료 목록
	public List<LectureArchive> getLectureArchiveListByPage(Map<String, Object> map) {
		return managerLectureArchiveMapper.selectLectureArchiveListByPage(map);
	}
		
	// 자료 카운팅
	public int selectLectureArchiveCount(int lectureNo) {
		return managerLectureArchiveMapper.selectLectureArchiveListCount(lectureNo);
	}
	
	// 자료 상세보기
	public LectureArchive getLectureArchiveOne(int lectureArchiveNo) {
		return managerLectureArchiveMapper.selectLectureArchiveOne(lectureArchiveNo);
	}
	
	// 자료 게시판 상세보기 조회수 증가
	public int updateLectureArchiveCountUp(int lectureArchiveNo) {
		return managerLectureArchiveMapper.updateLectureArchiveCount(lectureArchiveNo);
	}
	
	// 자료 첨부파일 전체 삭제
	// 자료 고유번호(archiveNo)
	@Transactional
	public void deleteManagerLectureArchive(int archiveNo) {
		// 강사의 수정, 삭제와 같은 순서로 자료를 먼저 잠금
		Access.found(managerLectureArchiveMapper.selectLectureArchiveNoForUpdate(archiveNo));
		
		// 게시물에 속해있는 첨부파일 목록 조회
		List<String> managerLectureArchiveFileList = managerLectureArchiveFileMapper.selectManagerLectureArchiveFileList(archiveNo);
		
		// 데이터베이스의 첨부파일 목록 삭제
		managerLectureArchiveFileMapper.deleteManagerLectureArchiveFileAll(archiveNo);
		
		// 데이터베이스의 게시물 삭제
		Access.changed(managerLectureArchiveMapper.deleteManagerLectureArchive(archiveNo));
		
		// 실제 파일 삭제
		for (String s: managerLectureArchiveFileList) {
			fileStore.delete("archiveFile", s);
		}
	}
}
