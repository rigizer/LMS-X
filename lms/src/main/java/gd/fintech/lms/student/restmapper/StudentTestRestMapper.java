package gd.fintech.lms.student.restmapper;

import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import gd.fintech.lms.vo.Answersheet;

@Mapper
public interface StudentTestRestMapper {
	// 해당 답안지가 이미 존재하는지
	public int selectCheckAnswersheet(Answersheet answersheet);
	// 해당 답안지를 제출
	public int insertAnswersheet(Answersheet answersheet);
	// 해당 답안지를 수정
	public int updateAnswersheet(Answersheet answersheet);

	// 문제를 다 풀었는지
	public int selectCheckTestFinish(Map<String, Object> map);
	
	// 답안이 정답일 경우 점수 반영
	public int updateAnswerScore(Answersheet answersheet);
	
	// 시험이 제출일인지
	public int selectCheckTestDate(int lectureNo);
	
	// 답안을 저장하는 동안 문제가 삭제되지 않도록 공유 잠금
	public Integer selectMultiplechoiceNoForShare(int multiplechoiceNo);
	
	// 응시할 수 있는 문제의 강좌 번호 (응시 기간이 아니거나 수강생이 아니면 null)
	public Integer selectAnswerableLectureNo(@Param("multiplechoiceNo") int multiplechoiceNo, @Param("accountId") String accountId);
}
