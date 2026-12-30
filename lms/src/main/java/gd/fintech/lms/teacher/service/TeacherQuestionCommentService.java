package gd.fintech.lms.teacher.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.teacher.mapper.TeacherQuestionCommentMapper;
import gd.fintech.lms.vo.QuestionComment;

@Service
@Transactional
@RequiredArgsConstructor
public class TeacherQuestionCommentService {
	private final TeacherQuestionCommentMapper teacherQuestionCommentMapper;
	
	// 댓글 리스트 출력
	// 질문 고유 번호(questionNo)
	public List<QuestionComment> getTeacherQuestionCommentListByPage(int questionNo, int beginRow, int rowPerPage) {
		Map<String, Integer> map = Map.of(
				"questionNo", questionNo,	// 질문 고유 번호
				"beginRow", beginRow,	// 시작 데이터
				"rowPerPage", rowPerPage);	// 한 페이지 당 표시할 데이터 수
		
		List<QuestionComment> teacherQuestionCommentList = teacherQuestionCommentMapper.selectTeacherQuestionCommentListByPage(map);
		

		return teacherQuestionCommentList;
	}
	
	// 질문 게시판에 있는 댓글 개수 계산
	// 질문 고유 번호(questionNo) 사용
	public int getCountTeacherQuestionComment(int questionNo) {
		return teacherQuestionCommentMapper.selectQuestionCommentCount(questionNo);
	}
	
	// 질문 게시판에 있는 댓글 추가
	// 확인한 뒤에 조회수가 바뀌어도 저장되도록 READ_COMMITTED로 실행
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public int insertTeacherQuestionComment(QuestionComment questionComment, int lectureNo) {
		// 해당 강좌의 질문이 아니면 중단
		Access.found(teacherQuestionCommentMapper.selectQuestionNo(questionComment.getQuestionNo(), lectureNo));
		return teacherQuestionCommentMapper.insertQuestionComment(questionComment);
	}
	
	// 질문 게시판에 있는 댓글 삭제
	// 댓글 고유 번호(questionCommentNo) 사용
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void deleteTeacherQuestionComment(QuestionComment questionComment, int lectureNo) {
		// 질문 삭제와 같은 순서로 질문을 먼저 잠금
		Access.found(teacherQuestionCommentMapper.selectQuestionNoForUpdate(questionComment.getQuestionNo(), lectureNo));
		Access.changed(teacherQuestionCommentMapper.deleteQuestionComment(questionComment, lectureNo));
	}
	
	// 댓글 수정
	// QuestionComment 객체에 담긴 데이터 수정
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void updateTeacherQuestionComment(QuestionComment questionComment, int lectureNo) {
		Access.changed(teacherQuestionCommentMapper.updateTeacherQuestionComment(questionComment, lectureNo));
	}
	
	// 댓글 상세보기
	// 댓글 고유 번호(questionCommentNo) 사용
	public QuestionComment getTeacherQuestionCommentOne(QuestionComment questionComment, int lectureNo) {
		return Access.found(teacherQuestionCommentMapper.selecteTeacherQuestionCommentOne(questionComment, lectureNo));
	}
}
