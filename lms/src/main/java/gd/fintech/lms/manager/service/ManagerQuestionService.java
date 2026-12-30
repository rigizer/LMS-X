package gd.fintech.lms.manager.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.manager.mapper.ManagerQuestionCommentMapper;
import gd.fintech.lms.manager.mapper.ManagerQuestionFileMapper;
import gd.fintech.lms.manager.mapper.ManagerQuestionMapper;
import gd.fintech.lms.vo.Question;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerQuestionService {
	private final ManagerQuestionMapper managerQuestionMapper;
	private final ManagerQuestionFileMapper managerQuestionFileMapper;
	private final ManagerQuestionCommentMapper managerQuestionCommentMapper;
	private final FileStore fileStore;
	
	// 강의에 대한 질문 게시판 목록
	public List<Question> getManagerQuestionListByPage(int lectureNo, int beginRow, int rowPerPage) {
		Map<String, Integer> map = Map.of(
				"lectureNo", lectureNo,	//강의실 고유 번호
				"beginRow", beginRow,	//시작 데이터
				"rowPerPage", rowPerPage);	// 한 페이지 당 표시할 데이터 수
		
		List<Question> managerQuestionList = managerQuestionMapper.selectManagerQuestionListByPage(map);
		
		return managerQuestionList;
	}
	
	// 질문 게시판 페이징 카운팅
	public int getManagerCountQuestion(int lectureNo) {
		return managerQuestionMapper.selectManagerQuestionCount(lectureNo);
	}
	
	// 질문 게시판 삭제 (댓글과 첨부파일도 함께 삭제)
	// 댓글 수정은 질문을 잠그지 않으므로, 삭제하는 동안 댓글이 바뀌어도 처리되도록 READ_COMMITTED로 실행
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void deleteManagerQuestion(int questionNo) {
		// 삭제하는 동안 댓글이나 첨부파일이 추가되지 않도록 질문을 먼저 잠금
		Access.found(managerQuestionMapper.selectQuestionNoForUpdate(questionNo));
		
		List<String> questionFileList = managerQuestionFileMapper.selectManagerQuestionFileNameList(questionNo);
		
		managerQuestionFileMapper.deleteManagerQuestionFile(questionNo);
		managerQuestionCommentMapper.deleteManagerQuestionCommentByQuestion(questionNo);
		
		Access.changed(managerQuestionMapper.deleteManagerQuestion(questionNo));
		
		// 실제 파일 삭제
		for(String fn : questionFileList) {
			fileStore.delete("questionFile", fn);
		}
	}
	
	// 질문 게시판 상세보기
	public Question getManagerQuestionOne(int questionNo) {
		Question questionOne = managerQuestionMapper.selectManagerQuestionOne(questionNo);
		return questionOne;
	}
	
	// 질문 게시판 상세보기 조회수 증가
	public int updateManagerQuestionCountUp(int questionNo) {
		return managerQuestionMapper.updateManagerQuestionCount(questionNo);
	}
	
	// 질문 첨부파일 다운로드 횟수 증가
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public int updateQuestionFileCount(String uuid, int lectureNo) {
		Access.changed(managerQuestionFileMapper.updateQuestionFileCount(uuid, lectureNo));
		return managerQuestionFileMapper.selectQuestionFileCount(uuid);
	}
}
