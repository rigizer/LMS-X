package gd.fintech.lms.student.restservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.student.restmapper.StudentQnaRestMapper;
import gd.fintech.lms.vo.Question;

@Service
@Transactional
public class StudentQnaRestService {
	@Autowired StudentQnaRestMapper studentQnaRestMapper;
	@Autowired private FileStore fileStore;
	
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
	public boolean checkQnaPassword(int questionNo, String accountId, String questionPassword) {
		Question question = Access.found(studentQnaRestMapper.selectQnaPassword(questionNo, accountId));
		String password = question.getQuestionPassword();
		return password == null || password.isEmpty() || password.equals(questionPassword);
	}
}
