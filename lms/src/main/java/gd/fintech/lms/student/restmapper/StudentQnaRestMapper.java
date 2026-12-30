package gd.fintech.lms.student.restmapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import gd.fintech.lms.vo.Question;

@Mapper
public interface StudentQnaRestMapper {
	
	// 질문 게시판 첨부파일 다운로드 횟수 증가
	int updateQnaFileCount(@Param("questionFileUuid") String questionFileUuid, @Param("accountId") String accountId);
	
	// 질문 게시판 첨부파일 다운로드 횟수 가져오기
	int selectQnaFileCount(String questionFileUuid);
	
	// 질문 게시판 첨부파일 한개 삭제
	int deleteQnaFileOne(@Param("questionFileUuid") String questionFileUuid, @Param("accountId") String accountId);
	
	// 질문 비밀글 비밀번호 확인
	Question selectQnaPassword(@Param("questionNo") int questionNo, @Param("accountId") String accountId);
	
	// 첨부파일이 있는 질문 번호
	public Integer selectQuestionNoByFile(String questionFileUuid);
	
	// 첨부파일이 있는 본인 질문을 잠그고 조회
	public Integer selectQuestionNoForUpdate(@Param("questionNo") int questionNo, @Param("accountId") String accountId);
}
