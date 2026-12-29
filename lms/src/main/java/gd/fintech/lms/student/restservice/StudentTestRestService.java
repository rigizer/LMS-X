package gd.fintech.lms.student.restservice;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.student.restmapper.StudentTestRestMapper;
import gd.fintech.lms.vo.Answersheet;

@Service
@Transactional
public class StudentTestRestService {
	@Autowired StudentTestRestMapper studentTestRestMapper;
	
	// 해당 문제의 답안을 이미 제출 했는지
	public int selectCheckAnswersheet(Answersheet answersheet) {
		return studentTestRestMapper.selectCheckAnswersheet(answersheet);
	}
	// 해당 답안지를 제출
	public void insertAnswersheet(Answersheet answersheet) {
		setAnswerableLecture(answersheet);
		studentTestRestMapper.insertAnswersheet(answersheet);
		studentTestRestMapper.updateAnswerScore(answersheet);
	}
	
	// 해당 답안지를 수정
	public void updateAnswersheet(Answersheet answersheet) {
		setAnswerableLecture(answersheet);
		Access.changed(studentTestRestMapper.updateAnswersheet(answersheet));
		studentTestRestMapper.updateAnswerScore(answersheet);
	}
	
	// 응시 기간과 수강 여부를 확인하고, 강좌 번호는 요청 값이 아니라 문제의 강좌로 지정
	private void setAnswerableLecture(Answersheet answersheet) {
		Integer lectureNo = studentTestRestMapper.selectAnswerableLectureNo(answersheet.getMultiplechoiceNo(), answersheet.getAccountId());
		if (lectureNo == null) {
			throw new NoticeException(HttpStatus.FORBIDDEN, "평가 기간이 아닙니다.");
		}
		answersheet.setLectureNo(lectureNo);
	}
	
	// 문제를 다 풀었는지
	public int selectCheckTestFinish(Map<String, Object> map) {
		return studentTestRestMapper.selectCheckTestFinish(map);
	}
	
	// 시험 제출기간인지
	public int selectCheckTestDate(int lectureNo) {
		return studentTestRestMapper.selectCheckTestDate(lectureNo);
	}
}
