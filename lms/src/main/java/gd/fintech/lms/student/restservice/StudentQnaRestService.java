package gd.fintech.lms.student.restservice;

import java.time.Duration;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.common.OpenedQuestions;
import gd.fintech.lms.common.QuestionPassword;
import gd.fintech.lms.common.RequestLimiter;
import gd.fintech.lms.student.restmapper.StudentQnaRestMapper;

@Service
// 횟수 증가가 질문 행을 잠그지 않도록 READ_COMMITTED로 실행
@Transactional(isolation = Isolation.READ_COMMITTED)
@RequiredArgsConstructor
public class StudentQnaRestService {
	private static final Duration WINDOW = Duration.ofMinutes(10);
	
	private final StudentQnaRestMapper studentQnaRestMapper;
	private final FileStore fileStore;
	private final QuestionPassword questionPassword;
	private final RequestLimiter requestLimiter;
	
	// 본인 질문의 첨부파일 한개만 삭제
	public int deleteStudentQnaFileOne(String questionFileUuid, String accountId) {
		// 질문 삭제와 같은 순서로 질문을 먼저 잠금
		// 한 문장으로 합치면 잠금을 기다리는 사이 바뀐 행에서 1020 오류가 나므로 번호를 따로 조회
		int questionNo = Access.found(studentQnaRestMapper.selectQuestionNoByFile(questionFileUuid));
		Access.found(studentQnaRestMapper.selectQuestionNoForUpdate(questionNo, accountId));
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
