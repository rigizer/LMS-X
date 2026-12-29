package gd.fintech.lms.student.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.student.service.StudentLectureService;
import gd.fintech.lms.vo.ClassRegistration;
import gd.fintech.lms.vo.ClassRegistrationCancel;
import gd.fintech.lms.vo.Lecture;
import gd.fintech.lms.vo.LectureAndClassRegistrationAndSubjectAndTextbookAndClassroom;

@Controller
@RequiredArgsConstructor
public class StudentLectureController {
	private final StudentLectureService studentLectureService;
	
	// 학생 수강 상세보기
	@GetMapping("auth/student/lecture/classOne/{lectureNo}")
	public String classOne(Model model,ServletRequest request,
			@PathVariable(name="lectureNo") int lectureNo) {
		// 세션에서 학생 아이디 가져오기
		HttpSession session = ((HttpServletRequest)request).getSession();	
		String studentId = (String)session.getAttribute("loginId");
		
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("lectureNo", lectureNo);
		map.put("studentId", studentId);
		
		// 수강 리스트 가져오기
		LectureAndClassRegistrationAndSubjectAndTextbookAndClassroom lcstc = studentLectureService.selectStudentClassOne(map);
		
		model.addAttribute("lcstc", lcstc);
		return "/auth/student/lecture/classOne";
	}
	
	// 학생이 수강하는 강의의 후기를 수정하는 액션
	@PostMapping("auth/student/lecture/updateClassReview")
	public String updateClassReview(ClassRegistration classRegistration, HttpSession session) {
		classRegistration.setAccountId((String)session.getAttribute("loginId"));
		studentLectureService.updateStudentClassReview(classRegistration);
		return "redirect:/auth/student/lecture/classOne/" + classRegistration.getLectureNo();
	}
	
	// 학생의 수강신청을 위한 강좌 목록
	@GetMapping("auth/student/lecture/lectureList/{currentPage}")
	public String lectureList(Model model,
			@PathVariable(name="currentPage") int currentPage) {
		int rowPerPage = 10; // 한페이지에 출력할 개수
		int totalCount = studentLectureService.selectStudentLectureListEndPage(); // 게시글 총 개수
		int beginRow = (currentPage - 1) * rowPerPage; // 시작 페이지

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
		// 강좌 목록 가져오기
		Map<String, Object> map = new HashMap<>();
		map.put("beginRow", beginRow);
		map.put("rowPerPage", rowPerPage);
		List<Lecture> lectureList = studentLectureService.selectStudentLectureListByPage(map);

		
		int navPerPage = 10; // 네비에 출력될 페이지 개수
		int navFirstPage = currentPage - (currentPage % navPerPage) + 1; // 네비의 첫 페이지 
		int navLastPage = navFirstPage + navPerPage - 1; // 네비의 마지막 페이지
		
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
		if (nextPage > lastPage) {
			nextPage = lastPage;
		}
		
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("lastPage", lastPage);
		
		model.addAttribute("navPerPage", navPerPage);
		model.addAttribute("navFirstPage", navFirstPage);
		model.addAttribute("navLastPage", navLastPage);

		model.addAttribute("prePage", prePage);
		model.addAttribute("nextPage", nextPage);
		
		model.addAttribute("lectureList", lectureList);
		return "/auth/student/lecture/lectureList";
	}
	
	// 학생 수강 신청 
	@PostMapping("auth/student/lecture/registrationClass")
	public String registrationClass(ClassRegistration classRegistration, ServletRequest request) {
		// 세션에서 로그인 아이디 가져옴
		HttpSession session = ((HttpServletRequest)request).getSession();
		String studentId = (String)session.getAttribute("loginId");
		
		// classRegistration에 데이터 추가
		classRegistration.setAccountId(studentId);
		
		// 수강 신청
		studentLectureService.insertRegistrationClass(classRegistration);
		
		return "redirect:/auth/student/index/1";
	}
	
	
	// 수강 대기 상태일시 수강 취소 액션
	@PostMapping("auth/student/lecture/cancelClass")
	public String cancelClass(ClassRegistrationCancel classRegistrationCancel,
			@RequestParam(name="lectureNo") int lectureNo, HttpSession session) {
		studentLectureService.updateClassRegistrationState(classRegistrationCancel, (String)session.getAttribute("loginId"));
		return "redirect:/auth/student/lecture/classOne/" + lectureNo;
	}
}
