package gd.fintech.lms.student.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import gd.fintech.lms.vo.Question;

@Mapper
public interface StudentQnaMapper {
	
	// 학생 : 강의별 질문 게시판 목록(페이징)
	List<Question> selectStudentQnaListByPage(Map<String, Object> map);
	
	// 학생 : 강의별 질문 게시판 상세보기
	Question selectStudentQnaOne(@Param("questionNo") int questionNo, @Param("lectureNo") int lectureNo);
	
	// 페이징을 위한 질문 게시글 수
	int selectQnaCount(int lectureNo);
	
	// 학생 : 질문 게시판 게시글 작성
	int insertStudentQna(Question question);
	
	// 학생 : 질문 게시판 게시글 삭제
	int deleteStudentQna(@Param("questionNo") int questionNo, @Param("lectureNo") int lectureNo, @Param("accountId") String accountId);
	
	// 학생 : 질문 게시판 게시글 수정
	int updateStudentQna(Question question);
	
	// 학생 : 질문 게시판 조회수 증가
	int updateQuestionCount(int questionNo);
	
	// 비밀글 비밀번호 목록 (암호화 전환)
	List<Question> selectQnaPasswordList();
	
	// 비밀글 비밀번호를 암호화된 값으로 변경 (그동안 바뀌지 않은 글만)
	int updateQnaPasswordHash(@Param("questionNo") int questionNo, @Param("oldPassword") String oldPassword, @Param("newPassword") String newPassword);
	
	// 삭제할 질문을 잠그고 조회
	Integer selectQuestionNoForUpdate(int questionNo);
}
