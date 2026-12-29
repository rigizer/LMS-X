package gd.fintech.lms.teacher.controller;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.teacher.service.TeacherLectureStudentService;
import gd.fintech.lms.vo.Attendance;
import gd.fintech.lms.vo.LectureAndStudentAndClassRegistration;
import gd.fintech.lms.vo.License;

@Controller
@RequiredArgsConstructor
public class TeacherLectureStudentController {
	private final TeacherLectureStudentService teacherLectureStudentService;
	
	// 강의를 듣는 학생 리스트
	@GetMapping("/auth/teacher/lecture/{lectureNo}/student/studentList/{currentPage}")
	public String studentList(Model model,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "currentPage") int currentPage) {
		
		Map<String, Object> map2 = new HashMap<>();
		map2.put("lectureNo", lectureNo);
		
		int rowPerPage = 10; // 한페이지에 출력할 개수
		int totalCount = teacherLectureStudentService.getTeacherLectureStudentCount(map2);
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
		
		
		Map<String, Object> map = new HashMap<>();
		map.put("beginRow", beginRow);
		map.put("rowPerPage", rowPerPage);
		map.put("lectureNo", lectureNo);
		
		List<LectureAndStudentAndClassRegistration> LASACR = teacherLectureStudentService.selectTeacherLecutreStudentListByPage(map);
		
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
		
		model.addAttribute("LASACR",LASACR);
		
		return "/auth/teacher/lecture/student/studentList";
	}
	
	// 강의를 듣는 학생의 개인정보
	@GetMapping("/auth/teacher/lecture/{lectureNo}/student/studentOne/{accountId}/{currentYear}/{currentMonth}")
	public String teacherLectureStudentOne(Model model,
			@PathVariable(name = "lectureNo") int lectureNo,
			@PathVariable(name = "accountId") String accountId,
			@PathVariable(name = "currentYear") int currentYear,
			@PathVariable(name = "currentMonth") int currentMonth) {
		
		Map<String, Object> map = new HashMap<>();
		map.put("lectureNo",lectureNo);
		map.put("accountId", accountId);
		
		// 이번 달 (currentYear와 currentMonth의 값이 모두 넘어왔을 경우 해당 월)
		YearMonth month = YearMonth.now();
		if (currentYear != -1 && currentMonth != -1) {
			// 이전, 다음 달 이동으로 0월이나 13월이 넘어오면 전년도 12월, 다음 연도 1월로 처리
			month = YearMonth.of(currentYear, 1).plusMonths(currentMonth - 1L);
		}
		
		currentYear = month.getYear();
		currentMonth = month.getMonthValue();
		int lastDay = month.lengthOfMonth();						// 월 마지막 날짜
		int firstDayOfWeek = month.atDay(1).getDayOfWeek().getValue() % 7 + 1;	// 1일의 요일 (1: 일요일 ~ 7: 토요일)
		
		// 해당 강좌의 수강생이 아니면 중단
		LectureAndStudentAndClassRegistration LASACR = teacherLectureStudentService.getStudentOne(map);
		
		List<Attendance> attendanceList = teacherLectureStudentService.getTeacherAttendanceByStudentAndMonth(lectureNo, currentYear, currentMonth, accountId);
		String studentImage = teacherLectureStudentService.getTeacherLectureStudentOneImage(accountId);
		List<License> studentLicenseList = teacherLectureStudentService.getTeacherLectureStudentOneLicense(accountId);
		
		model.addAttribute("currentYear", currentYear);					// 년도
		model.addAttribute("currentMonth", currentMonth);				// 월
		model.addAttribute("lastDay", lastDay);							// 마지막 날
		model.addAttribute("firstDayOfWeek", firstDayOfWeek);			// 1일의 요일
		
		model.addAttribute("studentLicenseList",studentLicenseList);
		model.addAttribute("studentImage",studentImage);
		model.addAttribute("LASACR", LASACR);							// vo
		model.addAttribute("attendanceList", attendanceList);
		
		return "/auth/teacher/lecture/student/studentOne";
	}	
}
