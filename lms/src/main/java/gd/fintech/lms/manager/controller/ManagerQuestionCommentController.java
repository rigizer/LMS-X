package gd.fintech.lms.manager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import lombok.RequiredArgsConstructor;

import gd.fintech.lms.manager.service.ManagerQuestionCommentService;

@Controller
@RequiredArgsConstructor
public class ManagerQuestionCommentController {
	private final ManagerQuestionCommentService managerQuestionCommentService;

	// 댓글 삭제
	@PostMapping("/auth/manager/lecture/{lectureNo}/question/questionOne/{questionNo}/deleteQuestionComment/{questionCommentNo}")
	public String deleteManagerQuestionComment(
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo,
			@PathVariable(name = "questionCommentNo") int questionCommentNo) {
		managerQuestionCommentService.deleteManagerQuestionComment(questionCommentNo, questionNo);
		return "redirect:/auth/manager/lecture/" + lectureNo + "/question/questionOne/" + questionNo + "/1";
	}
}
