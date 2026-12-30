package gd.fintech.lms.manager.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import gd.fintech.lms.vo.QuestionComment;

@Mapper
public interface ManagerQuestionCommentMapper {
	// 질문 댓글 리스트
	List<QuestionComment> selectManagerQuestionCommentListByPage(Map<String, Integer> map);
	
	// 질문 댓글 수
	int selectManagerQuestionCommentCount(int questionNo);
	
	// 질문 댓글 삭제
	int deleteManagerQuestionComment(@Param("questionCommentNo") int questionCommentNo, @Param("questionNo") int questionNo);
	
	// 질문의 댓글 전체 삭제
	int deleteManagerQuestionCommentByQuestion(int questionNo);
	
	// 질문 댓글 상세 보기
	QuestionComment selectManagerQuestionCommentOne(int questionCommentNo);
}
