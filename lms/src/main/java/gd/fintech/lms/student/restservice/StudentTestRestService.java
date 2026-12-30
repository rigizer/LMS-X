package gd.fintech.lms.student.restservice;

import java.util.Map;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.student.restmapper.StudentTestRestMapper;
import gd.fintech.lms.vo.Answersheet;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
@RequiredArgsConstructor
public class StudentTestRestService {
	private final StudentTestRestMapper studentTestRestMapper;
	
	// 해당 문제의 답안을 이미 제출 했는지
	public int selectCheckAnswersheet(Answersheet answersheet) {
		return studentTestRestMapper.selectCheckAnswersheet(answersheet);
	}
	// 해당 답안지를 제출 (이미 제출한 문제이면 409)
	public void insertAnswersheet(Answersheet answersheet) {
		setAnswerableLecture(answersheet);
		checkAnswerSelect(answersheet);
		try {
			studentTestRestMapper.insertAnswersheet(answersheet);
		} catch (DuplicateKeyException e) {
			throw new NoticeException(HttpStatus.CONFLICT, "이미 답안을 제출한 문제입니다. 답을 다시 선택해 주세요.");
		}
		studentTestRestMapper.updateAnswerScore(answersheet);
	}
	
	// 해당 답안지를 수정
	public void updateAnswersheet(Answersheet answersheet) {
		setAnswerableLecture(answersheet);
		checkAnswerSelect(answersheet);
		Access.changed(studentTestRestMapper.updateAnswersheet(answersheet));
		studentTestRestMapper.updateAnswerScore(answersheet);
	}
	
	// 응시 기간과 수강 여부를 확인하고, 강좌 번호는 요청 값이 아니라 문제의 강좌로 지정
	private void setAnswerableLecture(Answersheet answersheet) {
		// 문제 삭제와 같은 순서로 문제를 먼저 잠금 (삭제된 문제이면 아래에서 403)
		studentTestRestMapper.selectMultiplechoiceNoForShare(answersheet.getMultiplechoiceNo());
		Integer lectureNo = studentTestRestMapper.selectAnswerableLectureNo(answersheet.getMultiplechoiceNo(), answersheet.getAccountId());
		if (lectureNo == null) {
			throw new NoticeException(HttpStatus.FORBIDDEN, "평가 기간이 아닙니다.");
		}
		answersheet.setLectureNo(lectureNo);
	}
	
	// 보기 번호는 1 ~ 5번
	private void checkAnswerSelect(Answersheet answersheet) {
		String answerSelect = String.valueOf(answersheet.getAnswerSelect());
		if (!answerSelect.matches("[1-5]")) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "보기 번호가 올바르지 않습니다.");
		}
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
