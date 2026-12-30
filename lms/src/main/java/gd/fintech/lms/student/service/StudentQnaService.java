package gd.fintech.lms.student.service;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.common.OpenedQuestions;
import gd.fintech.lms.common.QuestionPassword;
import gd.fintech.lms.student.mapper.StudentQnaCommentMapper;
import gd.fintech.lms.student.mapper.StudentQnaFileMapper;
import gd.fintech.lms.student.mapper.StudentQnaMapper;
import gd.fintech.lms.vo.Question;
import gd.fintech.lms.vo.QuestionFile;
import gd.fintech.lms.vo.QuestionForm;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
@RequiredArgsConstructor
public class StudentQnaService {
	private final FileStore fileStore;
	private final QuestionPassword questionPassword;
	private final StudentQnaMapper studentQnaMapper;
	private final StudentQnaFileMapper studentQnaFileMapper;
	private final StudentQnaCommentMapper studentQnaCommentMapper;
	
	// 질문 게시판 상세보기 조회수 증가
	public int updateStudentQnaCountUp(int questionNo) {
		return studentQnaMapper.updateQuestionCount(questionNo);
	}
	
	// 학생 : 질문 게시판 상세보기 (해당 강좌의 질문이 아니면 중단)
	public Question getStudentQnaOne(int questionNo, int lectureNo) {
		return Access.found(studentQnaMapper.selectStudentQnaOne(questionNo, lectureNo));
	}
	
	// 학생 : 본인이 작성한 질문 (수정 화면)
	public Question getMyQnaOne(int questionNo, int lectureNo, String accountId) {
		Question question = getStudentQnaOne(questionNo, lectureNo);
		Access.check(question.getAccountId().equals(accountId));
		return question;
	}
	
	// 비밀글은 작성자이거나 비밀번호를 확인한 세션에서만 볼 수 있음
	public boolean canRead(Question question, HttpSession session) {
		return question.getAccountId().equals(session.getAttribute("loginId"))
				|| OpenedQuestions.isOpen(session, question.getQuestionNo(), question.getQuestionPassword());
	}
	
	// 학생 : 질문 게시판 리스트 페이지별 보기 (페이징)
	public List<Question> getStudenQnaListByPage(Map<String, Object>map) {
		return studentQnaMapper.selectStudentQnaListByPage(map);
	}
	
	// 질문 게시판의 게시글 수를 확인, endPage 수를 구하기
	public int getCountStudentQnaList(int lectureNo) {
		return studentQnaMapper.selectQnaCount(lectureNo);
	}
	
	// 질문 게시판 게시글 작성
	public void insertQuestion(QuestionForm questionForm) {
		//question 변수 생성
		Question question = new Question();
		
		//set -> questionForm.get 질문 내용 추가
		question.setAccountId(questionForm.getAccountId());
		question.setQuestionWriter(questionForm.getQuestionWriter());
		question.setLectureNo(questionForm.getLectureNo());
		question.setQuestionTitle(questionForm.getQuestionTitle());
		question.setQuestionContent(questionForm.getQuestionContent());
		question.setQuestionCreatedate(questionForm.getQuestionCreatedate());
		question.setQuestionUpdatedate(questionForm.getQuestionUpdatedate());
		question.setQuestionPassword(questionPassword.encode(questionForm.getQuestionPassword()));
		studentQnaMapper.insertStudentQna(question);
		
		// 첨부파일 저장
		insertQuestionFile(question.getQuestionNo(), questionForm.getQuestionFile());
	}
	
	// questionNo에 따라 질문 삭제
	public void deleteStudentQnaByQnaNo(int questionNo, int lectureNo, String accountId) {
		// 본인이 작성한 질문이 아니면 중단
		getMyQnaOne(questionNo, lectureNo, accountId);
		// 삭제하는 동안 댓글이나 첨부파일이 추가되지 않도록 질문을 먼저 잠금
		Access.found(studentQnaMapper.selectQuestionNoForUpdate(questionNo));
		if (studentQnaCommentMapper.selectQnaCommentCount(questionNo) > 0) {
			throw new NoticeException(HttpStatus.CONFLICT, "댓글이 달린 질문은 삭제할 수 없습니다. 삭제가 필요하면 운영자에게 문의해 주세요.");
		}
		
		List<String> qnaFileList = studentQnaFileMapper.selectStudentQnaFileNameList(questionNo);
		studentQnaFileMapper.deleteStudentQnaFile(questionNo);
		Access.changed(studentQnaMapper.deleteStudentQna(questionNo, lectureNo, accountId));
		
		// 실제 파일 삭제
		for(String fn : qnaFileList) {
			fileStore.delete("questionFile", fn);
		}
	}

	// 질문 게시판 게시글 수정
	public void updateStudentQna(QuestionForm questionForm) {
		//question 변수 생성
		Question question = new Question();
		
		//set -> questionForm.get 질문 내용 추가
		question.setQuestionNo(questionForm.getQuestionNo());
		question.setLectureNo(questionForm.getLectureNo());
		question.setAccountId(questionForm.getAccountId());
		question.setQuestionTitle(questionForm.getQuestionTitle());
		question.setQuestionContent(questionForm.getQuestionContent());
		question.setQuestionUpdatedate(questionForm.getQuestionUpdatedate());
		question.setQuestionPassword(getUpdatedPassword(questionForm));
		Access.changed(studentQnaMapper.updateStudentQna(question));
		
		// 첨부파일 저장
		insertQuestionFile(question.getQuestionNo(), questionForm.getQuestionFile());
	}
	
	// 비밀번호를 새로 입력하지 않으면 기존 비밀번호 유지
	private String getUpdatedPassword(QuestionForm questionForm) {
		if (questionForm.getQuestionPassword() != null && !questionForm.getQuestionPassword().isEmpty()) {
			return questionPassword.encode(questionForm.getQuestionPassword());
		}
		return questionForm.isSecretOff() ? "" : getMyQnaOne(questionForm.getQuestionNo(), questionForm.getLectureNo(), questionForm.getAccountId()).getQuestionPassword();
	}
	
	// 첨부파일 저장과 정보 추가
	private void insertQuestionFile(int questionNo, List<MultipartFile> questionFile) {
		if (questionFile == null) {
			return;
		}
		for (MultipartFile mf : questionFile) {
			if (FileStore.isEmpty(mf)) {
				continue;
			}
			FileStore.StoredFile storedFile = fileStore.save("questionFile", mf);
			
			QuestionFile qf = new QuestionFile();
			qf.setQuestionNo(questionNo);
			qf.setQuestionFileUuid(storedFile.uuid());
			qf.setQuestionFileOriginal(storedFile.original());
			qf.setQuestionFileSize(storedFile.size());
			qf.setQuestionFileType(storedFile.type());
			studentQnaFileMapper.insertStudentQnaFile(qf);
		}
	}
	
}
