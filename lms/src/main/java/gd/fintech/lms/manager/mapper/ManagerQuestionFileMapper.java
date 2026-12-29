package gd.fintech.lms.manager.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ManagerQuestionFileMapper {
	
	// 질문 게시판 파일 이름 리스트
	List<String> selectManagerQuestionFileNameList(int questionNo);
	
	// 질문 게시판 파일 삭제
	int deleteManagerQuestionFile(int questionNo);
	
	// 질문 첨부파일 다운로드 횟수 증가
	int updateQuestionFileCount(@Param("uuid") String uuid, @Param("lectureNo") int lectureNo);
	
	// 질문 첨부파일 다운로드 횟수 가져오기
	int selectQuestionFileCount(String uuid);
}
