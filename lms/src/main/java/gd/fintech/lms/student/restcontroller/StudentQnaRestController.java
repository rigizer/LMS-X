package gd.fintech.lms.student.restcontroller;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.student.restservice.StudentQnaRestService;

@RestController
public class StudentQnaRestController {
	@Autowired StudentQnaRestService studentQnaRestService;
	
	// 질문 게시판 첨부파일 다운로드 횟수 증가
	@PostMapping("/auth/student/lecture/qna/studentQnaFileCount/{questionFileUuid}")
	public int studentQnaFileCount(HttpSession session, @PathVariable(name = "questionFileUuid") String questionFileUuid) {
		return studentQnaRestService.updateQnaFileCount(questionFileUuid, (String)session.getAttribute("loginId"));
	}
	
	// 질문 게시판 첨부파일 한개 삭제
	@GetMapping("/auth/student/lecture/qna/deleteQnaFileOne/{questionFileUuid}")
	public void deleteQnaFileOne(HttpSession session,
			@PathVariable(name = "questionFileUuid") String questionFileUuid) {
		studentQnaRestService.deleteStudentQnaFileOne(questionFileUuid, (String)session.getAttribute("loginId"));
	}
	
	// 질문 비밀글 비밀번호 확인 (저장된 비밀번호는 응답하지 않음)
	@PostMapping("auth/student/lecture/qna/checkQnaPassword/{questionNo}")
	public boolean checkQnaPassword(HttpSession session,
			@PathVariable(name = "questionNo") int questionNo,
			@RequestParam(name = "questionPassword", defaultValue = "") String questionPassword) {
		return studentQnaRestService.checkQnaPassword(questionNo, (String)session.getAttribute("loginId"), questionPassword);
	}
}
