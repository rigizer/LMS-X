package gd.fintech.lms.teacher.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import gd.fintech.lms.vo.Question;

@Mapper
public interface TeacherQuestionMapper {
	// 질문 목록 리스트
	// 강좌 고유 번호(lectureNo), 시작 데이터 번호(beginRow), 페이지 당 표시 데이터 수 (rowPerPage)를 사용
	List<Question> selectTeacherQuestionListByPage(Map<String, Integer> map);
	
	// 질문 목록 페이지 카운트
	// 강좌 고유 번호(lectureNo) 사용
	int selectTeacherQuestionListCount(int lectureNo);
	
	// 질문 상세보기
	// 강좌 질문 번호 사용
	List<Question> selecteTeacherQuestionOne(@Param("questionNo") int questionNo, @Param("lectureNo") int lectureNo);
	
	// 질문 게시판 조회수 증가
	// 강좌 질문 번호(questionNo) 사용
	int updateTeacherQuestionCountUp(@Param("questionNo") int questionNo, @Param("lectureNo") int lectureNo);
	
	// 질문 첨부파일 다운로드 횟수 증가
	int updateQuestionFileCount(@Param("uuid") String uuid, @Param("lectureNo") int lectureNo);
	
	// 질문 첨부파일 다운로드 횟수 가져오기
	int selectQuestionFileCount(String uuid);
}
