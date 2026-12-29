package gd.fintech.lms.student.restservice;

import java.time.Duration;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.common.OpenedQuestions;
import gd.fintech.lms.common.QuestionPassword;
import gd.fintech.lms.common.RequestLimiter;
import gd.fintech.lms.student.restmapper.StudentQnaRestMapper;

@Service
@Transactional
public class StudentQnaRestService {
	private static final Duration WINDOW = Duration.ofMinutes(10);
	
	@Autowired StudentQnaRestMapper studentQnaRestMapper;
	@Autowired private FileStore fileStore;
	@Autowired private QuestionPassword questionPassword;
	@Autowired private RequestLimiter requestLimiter;
	
	// 본인 질문의 첨부파일 한개만 삭제
	public int deleteStudentQnaFileOne(String questionFileUuid, String accountId) {
		int rows = studentQnaRestMapper.deleteQnaFileOne(questionFileUuid, accountId);
		Access.changed(rows);
		fileStore.delete("questionFile", questionFileUuid);
		return rows;
	}
	
	// 질문 게시판 첨부파일 다운로드 횟수 증가
	public int updateQnaFileCount(String questionFileUuid, String accountId) {
		Access.changed(studentQnaRestMapper.updateQnaFileCount(questionFileUuid, accountId));
		return studentQnaRestMapper.selectQnaFileCount(questionFileUuid);
	}
	
	// 질문 비밀글 비밀번호 확인 (수강 중인 강좌의 질문만)
	public boolean checkQnaPassword(int questionNo, HttpSession session, String password) {
		String accountId = (String)session.getAttribute("loginId");
		String saved = Access.found(studentQnaRestMapper.selectQnaPassword(questionNo, accountId)).getQuestionPassword();
		if (OpenedQuestions.isOpen(session, questionNo, saved)) {
			return true;
		}
		
		// 계정별, 계정과 질문별 시도 횟수 제한
		String key = "question:" + accountId;
		requestLimiter.check(key, 100, WINDOW);
		requestLimiter.check(key + ":" + questionNo, 10, WINDOW);
		if (!questionPassword.matches(password, saved)) {
			return false;
		}
		requestLimiter.reset(key + ":" + questionNo);
		OpenedQuestions.add(session, questionNo, saved);
		return true;
	}
}
