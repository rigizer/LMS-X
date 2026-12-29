package gd.fintech.lms.student.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.student.mapper.StudentQnaFileMapper;
import gd.fintech.lms.student.mapper.StudentQnaMapper;
import gd.fintech.lms.vo.Question;
import gd.fintech.lms.vo.QuestionFile;
import gd.fintech.lms.vo.QuestionForm;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class StudentQnaService {
	@Autowired private FileStore fileStore;
	@Autowired StudentQnaMapper studentQnaMapper;
	@Autowired StudentQnaFileMapper studentQnaFileMapper;
	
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
	
	// 비밀글은 작성자이거나 비밀번호가 맞아야 볼 수 있음
	public boolean canRead(Question question, String accountId, String questionPassword) {
		String password = question.getQuestionPassword();
		return password == null || password.isEmpty() || password.equals(questionPassword) || question.getAccountId().equals(accountId);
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
		question.setQuestionPassword(questionForm.getQuestionPassword());
		studentQnaMapper.insertStudentQna(question);
		
		// 첨부파일 저장
		insertQuestionFile(question.getQuestionNo(), questionForm.getQuestionFile());
	}
	
	// questionNo에 따라 질문 삭제
	public void deleteStudentQnaByQnaNo(int questionNo, int lectureNo, String accountId) {
		// 본인이 작성한 질문이 아니면 중단
		getMyQnaOne(questionNo, lectureNo, accountId);
		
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
		question.setQuestionPassword(questionForm.getQuestionPassword());
		Access.changed(studentQnaMapper.updateStudentQna(question));
		
		// 첨부파일 저장
		insertQuestionFile(question.getQuestionNo(), questionForm.getQuestionFile());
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
