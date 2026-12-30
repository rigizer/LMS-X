package gd.fintech.lms.manager.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.manager.mapper.ManagerQuestionCommentMapper;
import gd.fintech.lms.manager.mapper.ManagerQuestionMapper;
import gd.fintech.lms.vo.QuestionComment;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerQuestionCommentService {
	private final ManagerQuestionCommentMapper managerQuestionCommentMapper;
	private final ManagerQuestionMapper managerQuestionMapper;
	
	// 댓글 리스트 출력
	public List<QuestionComment> getManagerQuestionCommentListByPage(int questionNo, int beginRow, int rowPerPage) {
		Map<String, Integer> map = Map.of("questionNo", questionNo, "beginRow", beginRow, "rowPerPage", rowPerPage);
		
		List<QuestionComment> managerQuestionCommentList = managerQuestionCommentMapper.selectManagerQuestionCommentListByPage(map);
		
		return managerQuestionCommentList;
	}
	
	// 질문 게시판에 있는 댓글 개수 계산
	public int getManagerCountQuestionComment(int questionNo) {
		return managerQuestionCommentMapper.selectManagerQuestionCommentCount(questionNo);
	}
	
	// 질문 게시판에 있는 댓글 삭제
	public int deleteManagerQuestionComment(int questionCommentNo, int questionNo) {
		// 질문 삭제와 같은 순서로 질문을 먼저 잠금
		Access.found(managerQuestionMapper.selectQuestionNoForUpdate(questionNo));
		return managerQuestionCommentMapper.deleteManagerQuestionComment(questionCommentNo, questionNo);
	}
	
	// 댓글 상세보기
	public QuestionComment getManagerQuestionCommentOne(int questionCommentNo) {
		return managerQuestionCommentMapper.selectManagerQuestionCommentOne(questionCommentNo);
	}
}
