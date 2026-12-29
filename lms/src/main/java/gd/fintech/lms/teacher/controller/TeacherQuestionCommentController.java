package gd.fintech.lms.teacher.controller;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.teacher.service.TeacherQuestionCommentService;
import gd.fintech.lms.vo.QuestionComment;

@Controller
@RequiredArgsConstructor
public class TeacherQuestionCommentController {
	private final TeacherQuestionCommentService teacherQuestionCommentService;
	
	// 댓글 추가
	@PostMapping("/auth/teacher/lecture/{lectureNo}/question/questionOne/{questionNo}/insertTeacherQuestionComment")
	public String insertTeacherQuestionComment(QuestionComment questionComment,
			ServletRequest request,
			@PathVariable(value = "lectureNo") int lectureNo,
			@PathVariable(value = "questionNo") int questionNo) {
		
		// 세션에서 계정 아이디를 받아옴
		HttpSession session = ((HttpServletRequest)request).getSession();
		String accountId = (String)session.getAttribute("loginId");
		String loginName = (String)session.getAttribute("loginName");
		
		questionComment.setQuestionNo(questionNo);
		questionComment.setAccountId(accountId);
		questionComment.setQuestionCommentWriter(loginName);
		
		teacherQuestionCommentService.insertTeacherQuestionComment(questionComment, lectureNo);
		
		return "redirect:/auth/teacher/lecture/" + lectureNo + "/question/questionOne/" + questionNo + "/1";
	}
	
	// 댓글 삭제
	@PostMapping("/auth/teacher/lecture/{lectureNo}/question/questionOne/{questionNo}/deleteQuestionComment/{questionCommentNo}")
	public String deleteQuestionComment(HttpSession session, @PathVariable(value = "lectureNo") int lectureNo,
			@PathVariable(value = "questionNo") int questionNo,
			@PathVariable(value = "questionCommentNo") int questionCommentNo) {
		// 본인이 작성한 댓글만 처리
		QuestionComment questionComment = new QuestionComment();
		questionComment.setQuestionNo(questionNo);
		questionComment.setQuestionCommentNo(questionCommentNo);
		questionComment.setAccountId((String)session.getAttribute("loginId"));
		teacherQuestionCommentService.deleteTeacherQuestionComment(questionComment, lectureNo);
		return "redirect:/auth/teacher/lecture/" + lectureNo + "/question/questionOne/" + questionNo + "/1";
	}
	
	// 댓글 수정 Form
	@GetMapping("/auth/teacher/lecture/{lectureNo}/question/questionOne/{questionNo}/updateQuestionComment/{questionCommentNo}")
	public String updateQuestionComment(Model model, HttpSession session, @PathVariable(value = "lectureNo") int lectureNo,
			@PathVariable( value = "questionNo") int questionNo,
			@PathVariable( value = "questionCommentNo") int questionCommentNo) {
		// 본인이 작성한 댓글만 처리
		QuestionComment questionComment = new QuestionComment();
		questionComment.setQuestionNo(questionNo);
		questionComment.setQuestionCommentNo(questionCommentNo);
		questionComment.setAccountId((String)session.getAttribute("loginId"));
		questionComment = teacherQuestionCommentService.getTeacherQuestionCommentOne(questionComment, lectureNo);
		

		// model을 통해 View에 다음과 같은 정보를 보내준다.
		model.addAttribute("questionComment", questionComment);
		
		return "/auth/teacher/lecture/question/updateQuestionComment";
	}
	
	// 댓글 수정 액션
	@PostMapping("/auth/teacher/lecture/{lectureNo}/question/questionOne/{questionNo}/updateQuestionComment/{questionCommentNo}")
	public String updateQuestionComment(QuestionComment questionComment, HttpSession session,
			@PathVariable(value = "lectureNo") int lectureNo,
			@PathVariable(value = "questionNo") int questionNo,
			@PathVariable(value = "questionCommentNo") int questionCommentNo) {
		// 본인이 작성한 댓글만 처리
		questionComment.setQuestionNo(questionNo);
		questionComment.setQuestionCommentNo(questionCommentNo);
		questionComment.setAccountId((String)session.getAttribute("loginId"));
		teacherQuestionCommentService.updateTeacherQuestionComment(questionComment, lectureNo);
		
		// [Redirect] 댓글 입력 후 질문 상세보기 페이지로 이동
		return "redirect:/auth/teacher/lecture/" + lectureNo + "/question/questionOne/" + questionNo + "/1";
	}
}
