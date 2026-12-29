package gd.fintech.lms.student.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.OpenedQuestions;
import gd.fintech.lms.student.service.StudentQnaCommentService;
import gd.fintech.lms.student.service.StudentQnaService;
import gd.fintech.lms.vo.Question;
import gd.fintech.lms.vo.QuestionComment;
import gd.fintech.lms.vo.QuestionForm;

@Controller
public class StudentQnaController {
	// Autowired annotation 사용
	@Autowired private StudentQnaService studentQnaService;
	@Autowired private StudentQnaCommentService studentQnaCommentService;
	// Qna 리스트 페이징
	@GetMapping("/auth/student/lecture/{lectureNo}/qna/qnaList/{currentPage}")
	public String qnaList(Model model,
			@PathVariable(name = "currentPage", required = true) int currentPage,
			@PathVariable(name = "lectureNo", required = true) int lectureNo) {
		// 한 페이지에 출력할 게시물의 수
		int rowPerPage = 10;
		// 전체 데이터(게시글)의 수
		int totalCount = studentQnaService.getCountStudentQnaList(lectureNo);
		// 시작 페이지
		int beginRow = (currentPage - 1) * rowPerPage;
		
		// 마지막 페이지 구하기
		int lastPage = 0;
		if(totalCount % rowPerPage == 0) {
				lastPage = totalCount / rowPerPage;
		} else {
				lastPage = totalCount / rowPerPage + 1;			
		}

		// 전체 페이지가 0개이면 현재 페이지도 0으로 표시
		if (lastPage == 0) {
			currentPage = 0;
		}
		
		// 질문게시판 게시글 리스트 가져오기
		Map<String, Object> map = new HashMap<>();
		map.put("lectureNo", lectureNo);
		map.put("beginRow", beginRow);
		map.put("rowPerPage", rowPerPage);
		List<Question> question = studentQnaService.getStudenQnaListByPage(map);
		
		// 네비에 출력될 페이지 개수
		int navPerPage = 10; 
		// 네비의 첫 페이지
		int navFirstPage = currentPage - (currentPage % navPerPage) + 1;
		// 네비의 마지막 페이지
		int navLastPage = navFirstPage + navPerPage - 1; 
		
		// 현재 페이지가 10으로 나누어 떨어질 때
		if (currentPage % navPerPage == 0 && currentPage != 0) {
			navFirstPage = navFirstPage - navPerPage;
			navLastPage = navLastPage - navPerPage;
		}
		
		// 현재 페이지에 대한 이전 페이지
		int prePage;
		if (currentPage > 10) {
			prePage = currentPage - (currentPage % navPerPage) + 1 - 10;
		} else {
			prePage = 1;
		}

		// 현재 페이지에 대한 다음 페이지
		int nextPage = currentPage - (currentPage % navPerPage) + 1 + 10;
		if (nextPage > totalCount) {
			nextPage = totalCount;
		}
		
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("lastPage", lastPage);
		
		model.addAttribute("navPerPage", navPerPage);
		model.addAttribute("navFirstPage", navFirstPage);
		model.addAttribute("navLastPage", navLastPage);
		
		model.addAttribute("prePage", prePage);
		model.addAttribute("nextPage", nextPage);
		
		model.addAttribute("question", question);
		model.addAttribute("lectureNo", lectureNo);
		
		return "/auth/student/lecture/qna/qnaList";
	}
	
	// Qna 상세보기
	@GetMapping("/auth/student/lecture/{lectureNo}/qna/qnaOne/{questionNo}/{currentPage}/{questionPassword}")
	public String qnaOne(Model model, ServletRequest request,
			@PathVariable(name = "currentPage", required = true) int currentPage,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo,
			@PathVariable(name = "questionPassword") String questionPassword) {
		
		HttpSession session = ((HttpServletRequest)request).getSession();
		String accountId = (String)session.getAttribute("loginId");
		
		// 비밀글이면 작성자이거나 비밀번호가 맞을 때만 표시
		Question question = studentQnaService.getStudentQnaOne(questionNo, lectureNo);
		if (!studentQnaService.canRead(question, accountId, questionPassword)) {
			return "redirect:/auth/student/lecture/" + lectureNo + "/qna/qnaPassword/" + questionNo;
		}
		OpenedQuestions.add(session, questionNo);
		
		// 한 페이지에 출력할 게시물의 수
		int rowPerPage = 10;
		
		// 전체 데이터(댓글)의 수
		int totalCount = studentQnaCommentService.getCountQnaCommentList(questionNo);
		
		// 시작 페이지
		int beginRow = (currentPage - 1) * rowPerPage;
		
		// 마지막 페이지
		int lastPage = 0;
		if(totalCount % rowPerPage == 0) {
			lastPage = totalCount / rowPerPage;
		} else {
			lastPage = totalCount / rowPerPage + 1;			
		}
		
		
		studentQnaService.updateStudentQnaCountUp(questionNo);

		// Map
		Map<String, Object> map = new HashMap<>();
		map.put("lectureNo", lectureNo);
		map.put("questionNo", questionNo);
		map.put("beginRow", beginRow);
		map.put("rowPerPage", rowPerPage);

		List<QuestionComment> questionComment = studentQnaCommentService.getQnaCommentListByPage(map);
		
		// 네비에 출력될 페이지 개수
		int navPerPage = 10; 
		// 네비의 첫 페이지
		int navFirstPage = currentPage - (currentPage % navPerPage) + 1;
		// 네비의 마지막 페이지
		int navLastPage = navFirstPage + navPerPage - 1; 
		
		// 현재 페이지가 10으로 나누어 떨어질 때
		if (currentPage % navPerPage == 0 && currentPage != 0) {
			navFirstPage = navFirstPage - navPerPage;
			navLastPage = navLastPage - navPerPage;
		}
		
		// 현재 페이지에 대한 이전 페이지
		int prePage;
		if (currentPage > 10) {
			prePage = currentPage - (currentPage % navPerPage) + 1 - 10;
		} else {
			prePage = 1;
		}
		// 전체 페이지가 0개이면 현재 페이지도 0으로 표시
		if (lastPage == 0) {
			currentPage = 0;
		}
		// 현재 페이지에 대한 다음 페이지
		int nextPage = currentPage - (currentPage % navPerPage) + 1 + 10;
		if (nextPage > totalCount) {
			nextPage = totalCount;
		}
		
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("lastPage", lastPage);
		
		model.addAttribute("navPerPage", navPerPage);
		model.addAttribute("navFirstPage", navFirstPage);
		model.addAttribute("navLastPage", navLastPage);
		
		model.addAttribute("prePage", prePage);
		model.addAttribute("nextPage", nextPage);
		
		model.addAttribute("lectrueNo", lectureNo);
		model.addAttribute("question", question);
		model.addAttribute("questionComment",questionComment);
		model.addAttribute("accountId", accountId);
		return "/auth/student/lecture/qna/qnaOne";
	}

	// Qna 비밀글일시 비밀번호 입력폼
	@GetMapping("auth/student/lecture/{lectureNo}/qna/qnaPassword/{questionNo}")
	public String qnaPassword(
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo) {
		return "/auth/student/lecture/qna/qnaPassword";
	}
	
	// Qna 작성 폼
	@GetMapping("/auth/student/lecture/{lectureNo}/qna/insertQna")
	public String insertQna(Model model,
			@PathVariable(name = "lectureNo") int lectureNo) {
		
		model.addAttribute("lectureNo", lectureNo);
		return "/auth/student/lecture/qna/insertQna";
	}
	
	// Qna 작성 액션
	@PostMapping("/auth/student/lecture/{lectureNo}/qna/insertQna")
	public String insertQna(QuestionForm questionForm, ServletRequest request,
			@PathVariable(name = "lectureNo") int lectureNo) {
		
		// 세션에서 아이디 가져오기
		HttpSession session = ((HttpServletRequest)request).getSession();
		String accountId = (String)session.getAttribute("loginId");
		String loginName = (String)session.getAttribute("loginName");
		
		questionForm.setLectureNo(lectureNo);
		questionForm.setAccountId(accountId);
		questionForm.setQuestionWriter(loginName);
		
		studentQnaService.insertQuestion(questionForm);
		
		return "redirect:/auth/student/lecture/" + lectureNo + "/qna/qnaList/1";
		
	}
	
	// Qna 수정 폼
	@GetMapping("/auth/student/lecture/{lectureNo}/qna/updateQna/{questionNo}/{questionPassword}")
	public String updateQna(Model model, HttpSession session,
			@PathVariable(name = "questionNo") int questionNo,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionPassword") String questionPassword)  {
		
		// 본인이 작성한 질문만 수정 가능
		Question question = studentQnaService.getMyQnaOne(questionNo, lectureNo, (String)session.getAttribute("loginId"));
		
		// Map 안에 강좌번호 넣기
		Map<String, Object> map = new HashMap<>();
		map.put("lectureNo", lectureNo);
		
		model.addAttribute("lectrueNo", lectureNo);
		model.addAttribute("question", question);
		
		return "/auth/student/lecture/qna/updateQna";
	}
	
	// Qna 수정 액션
	@PostMapping("/auth/student/lecture/{lectureNo}/qna/updateQna/{questionNo}")
	public String updateQna(Model model, QuestionForm questionForm, HttpSession session,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo) {
		
		questionForm.setQuestionNo(questionNo);
		questionForm.setLectureNo(lectureNo);
		questionForm.setAccountId((String)session.getAttribute("loginId"));
		studentQnaService.updateStudentQna(questionForm);
		
		model.addAttribute("lectureNo", lectureNo);
		model.addAttribute("questionNo", questionNo);
		
		if(questionForm.getQuestionPassword() == null || questionForm.getQuestionPassword().equals("")) {
			questionForm.setQuestionPassword("0");
		}
		
		return "redirect:/auth/student/lecture/" + lectureNo + "/qna/qnaOne/" + questionNo + "/1/" + questionForm.getQuestionPassword();
		
	}
	
	// Qna 삭제
	@PostMapping("/auth/student/lecture/{lectureNo}/qna/deleteQuestion/{questionNo}")
	public String deleteQuestion(HttpSession session,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo) {
		studentQnaService.deleteStudentQnaByQnaNo(questionNo, lectureNo, (String)session.getAttribute("loginId"));
		
		return "redirect:/auth/student/lecture/" + lectureNo + "/qna/qnaList/1";
	}
	// 댓글 작성 
	@PostMapping("/auth/student/lecture/{lectureNo}/qna/qnaOne/{questionNo}/insertStduentQuestionComment/{questionPassword}")
	public String insertStduentQuestionComment(QuestionComment questionComment,
			ServletRequest request,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo,
			@PathVariable(name = "questionPassword") String questionPassword) {
		
		HttpSession session = ((HttpServletRequest)request).getSession();
		String accountId = (String)session.getAttribute("loginId");
		String loginName = (String)session.getAttribute("loginName");
		
		// 볼 수 있는 질문에만 댓글 작성 가능
		Question question = studentQnaService.getStudentQnaOne(questionNo, lectureNo);
		Access.check(studentQnaService.canRead(question, accountId, questionPassword));
		
		questionComment.setQuestionNo(questionNo);
		questionComment.setAccountId(accountId);
		questionComment.setQuestionCommentWriter(loginName);
		
		studentQnaCommentService.insertQnaComment(questionComment);
		
		return "redirect:/auth/student/lecture/" + lectureNo + "/qna/qnaOne/" + questionNo + "/1/" + questionPassword;
	}
	
	// 댓글 수정 폼
	@GetMapping("/auth/student/lecture/{lectureNo}/qna/qnaOne/{questionNo}/updateQuestionComment/{questionCommentNo}/{questionPassword}")
	public String updateStudentQuestionComment(Model model, HttpSession session,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo,
			@PathVariable(name = "questionCommentNo") int questionCommentNo,
			@PathVariable(name = "questionPassword") String questionPassword) {
		
	String accountId = (String)session.getAttribute("loginId");
	
	// 볼 수 있는 질문의 본인 댓글만 수정 가능
	Question question = studentQnaService.getStudentQnaOne(questionNo, lectureNo);
	Access.check(studentQnaService.canRead(question, accountId, questionPassword));
	QuestionComment questionComment = studentQnaCommentService.QnaCommentOne(questionCommentNo, questionNo, accountId);
	
	
	model.addAttribute("lectrueNo", lectureNo);
	model.addAttribute("questionNo", questionNo);
	model.addAttribute("question", question);
	model.addAttribute("questionCommentNo", questionCommentNo);
	model.addAttribute("questionComment", questionComment);
	
	return "/auth/student/lecture/qna/updateQuestionComment";
	}
	
	// 댓글 수정 액션
	@PostMapping("/auth/student/lecture/{lectureNo}/qna/qnaOne/{questionNo}/updateStduentQuestionComment/{questionPassword}")
	public String updateStduentQuestionComment(QuestionComment questionComment, HttpSession session,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo,
			@PathVariable(name = "questionPassword") String questionPassword) {
		
		questionComment.setQuestionNo(questionNo);
		questionComment.setAccountId((String)session.getAttribute("loginId"));
		studentQnaCommentService.updateQnaComment(questionComment);
		
		return "redirect:/auth/student/lecture/" + lectureNo + "/qna/qnaOne/" + questionNo + "/1/" + questionPassword;
	}
	
	// 댓글 삭제
	@PostMapping("/auth/student/lecture/{lectureNo}/qna/qnaOne/{questionNo}/deleteQuestionComment/{questionCommentNo}/{questionPassword}")
	public String deleteQuestionComment(HttpSession session,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "questionNo") int questionNo,
			@PathVariable(name = "questionCommentNo") int questionCommentNo,
			@PathVariable(name = "questionPassword") String questionPassword) {
		
		studentQnaCommentService.deleteQnaComment(questionCommentNo, questionNo, (String)session.getAttribute("loginId"));
		
		return "redirect:/auth/student/lecture/" + lectureNo + "/qna/qnaOne/" + questionNo + "/1/" + questionPassword;
	}
	
}
