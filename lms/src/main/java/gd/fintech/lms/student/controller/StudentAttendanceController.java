package gd.fintech.lms.student.controller;

import java.time.YearMonth;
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

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.student.service.StudentAttendanceService;
import gd.fintech.lms.vo.Attendance;

@Controller
@RequiredArgsConstructor
public class StudentAttendanceController {
	private final StudentAttendanceService studentAttendanceService;

	@GetMapping(value="auth/student/lecture/{lectureNo}/attendance/attendanceByMonth/{currentYear}/{currentMonth}")
	public String cashbookByMonth(Model model, ServletRequest request,
			@PathVariable(name = "lectureNo") int lectureNo, 
			@PathVariable(name = "currentYear") int currentYear,
			@PathVariable(name = "currentMonth") int currentMonth) { 

		HttpSession session = ((HttpServletRequest)request).getSession();
		
		String accountId = (String)session.getAttribute("loginId");

		// 이번 달 (currentYear와 currentMonth의 값이 모두 넘어왔을 경우 해당 월)
		YearMonth month = YearMonth.now();
		if (currentYear != -1 && currentMonth != -1) {
			// 이전, 다음 달 이동으로 0월이나 13월이 넘어오면 전년도 12월, 다음 연도 1월로 처리
			month = YearMonth.of(currentYear, 1).plusMonths(currentMonth - 1L);
		}

		int lastDay = month.lengthOfMonth();
		int firstDayOfWeek = month.atDay(1).getDayOfWeek().getValue() % 7 + 1; // 1일의 요일 (1: 일요일 ~ 7: 토요일)
		
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("lectureNo", lectureNo);
		map.put("accountId", accountId);
		map.put("currentYear", month.getYear());
		map.put("currentMonth", month.getMonthValue());
		 
		// 해당 달의 출석 리스트
		List<Attendance> attendanceList = studentAttendanceService.selectAttendanceList(map);
		// 전체일 출석률 
		double attendancePercent = studentAttendanceService.selectAttendancePercent(map);
		
		// 뷰 연결
		model.addAttribute("currentYear", month.getYear());
		model.addAttribute("currentMonth", month.getMonthValue());
		model.addAttribute("lastDay", lastDay);
		model.addAttribute("firstDayOfWeek", firstDayOfWeek);
		model.addAttribute("attendanceList", attendanceList);
		model.addAttribute("attendancePercent", attendancePercent);
		model.addAttribute("accountId", accountId);
		
		return "auth/student/lecture/attendance/attendanceByMonth";
	}
	
}
