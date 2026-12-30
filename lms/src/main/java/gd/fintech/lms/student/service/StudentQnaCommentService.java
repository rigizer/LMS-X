package gd.fintech.lms.student.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.student.mapper.StudentQnaCommentMapper;
import gd.fintech.lms.student.mapper.StudentQnaMapper;
import gd.fintech.lms.vo.QuestionComment;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentQnaCommentService {
	private final StudentQnaCommentMapper studentQnaCommentMapper;
	private final StudentQnaMapper studentQnaMapper;
	
	// 질문 게시판 댓글 리스트 목록 출력(페이징)
	public List<QuestionComment> getQnaCommentListByPage(Map<String, Object> map){
		return studentQnaCommentMapper.selectStudentQuestionCommentListByPage(map);
	}
	
	// 질문 게시판 댓글 수 확인
	public int getCountQnaCommentList(int questionNo) {
		return studentQnaCommentMapper.selectQnaCommentCount(questionNo);
	}
	
	// 질문 게시판 댓글 입력
	public void insertQnaComment(QuestionComment questionComment) {
		// 댓글을 추가하는 동안 질문이 삭제되지 않도록 먼저 잠금
		Access.found(studentQnaMapper.selectQuestionNoForUpdate(questionComment.getQuestionNo()));
		// 댓글 추가
		studentQnaCommentMapper.insertStudentQuestionComment(questionComment);
		return;
	}
	
	// 질문 게시판 댓글 수정
	public void updateQnaComment(QuestionComment questionComment) {
		Access.changed(studentQnaCommentMapper.updateStudentQuestionComment(questionComment));
	}
	
	// 질문 게시판 댓글 삭제
	public void deleteQnaComment(int questionCommentNo, int questionNo, String accountId) {
		// 질문 삭제와 같은 순서로 질문을 먼저 잠금
		Access.found(studentQnaMapper.selectQuestionNoForUpdate(questionNo));
		Access.changed(studentQnaCommentMapper.deleteStudentQuestionComment(questionCommentNo, questionNo, accountId));
	}
	
	// 질문 게시판 댓글 상세보기-수정
	public QuestionComment QnaCommentOne(int questionCommentNo, int questionNo, String accountId) {
		return Access.found(studentQnaCommentMapper.selectStudentQuestionCommmentOne(questionCommentNo, questionNo, accountId));
	}
}
