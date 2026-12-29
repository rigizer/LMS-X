package gd.fintech.lms.teacher.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.teacher.service.TeacherAttendanceService;
import gd.fintech.lms.vo.Attendance;

@Controller
@RequiredArgsConstructor
public class TeacherAttendanceController {
	private final TeacherAttendanceService teacherAttendanceService;
	
	// Logger 사용
	private final Logger logger = LoggerFactory.getLogger(this.getClass());
	
	// 월별 출석 목록
	@GetMapping(value = "/auth/teacher/lecture/{lectureNo}/attendance/attendanceCalendarByMonth/{currentYear}/{currentMonth}")
	public String attendanceByMonth(Model model, 
			@PathVariable(name = "lectureNo") int lectureNo, 			// 강좌 고유번호
			@PathVariable(name = "currentYear") int currentYear, 		// 조회 년
			@PathVariable(name = "currentMonth") int currentMonth) {	// 조회 월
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
		
		// model을 통해 View에 다음과 같은 정보들을 보내준다
		model.addAttribute("currentYear", currentYear);					// 년도
		model.addAttribute("currentMonth", currentMonth);				// 월
		model.addAttribute("lastDay", lastDay);							// 마지막 날
		model.addAttribute("firstDayOfWeek", firstDayOfWeek);			// 1일의 요일
		
		// [View] /auth/teacher/lecture/attendance/attendanceCalendarByMonth.jsp
		return "/auth/teacher/lecture/attendance/attendanceCalendarByMonth";
	}
	
	// 일별 출석 목록
	@GetMapping(value = "/auth/teacher/lecture/{lectureNo}/attendance/attendanceCalendarByDay/{target}/{currentYear}/{currentMonth}/{currentDay}")
	public String attendanceByDay(Model model, 
			@PathVariable(name = "lectureNo") int lectureNo, 							// 강좌 고유번호
			@PathVariable(name = "target") String target, 								// pre, next
			@PathVariable(name = "currentYear", required = true) int currentYear, 		// 현재 년
			@PathVariable(name = "currentMonth", required = true) int currentMonth, 	// 현재 월
			@PathVariable(name = "currentDay", required = true) int currentDay) {		// 현재 일
		// 범위를 벗어난 월과 일은 앞뒤 날짜로 넘겨서 계산
		LocalDate targetDay = LocalDate.of(currentYear, 1, 1).plusMonths(currentMonth - 1L).plusDays(currentDay - 1L);
		
		if (target.equals("pre")) {					// 이전 날짜 이동
			targetDay = targetDay.minusDays(1);
		} else if (target.equals("next")) {			// 다음 날짜 이동
			targetDay = targetDay.plusDays(1);
		}
		
		List<Attendance> attendanceList = teacherAttendanceService.getTeacherAttendanceListByDay(
				lectureNo, 
				targetDay.getYear(), 
				targetDay.getMonthValue(), 
				targetDay.getDayOfMonth());
		

		// model을 통해 View에 다음과 같은 정보들을 보내준다
		model.addAttribute("attendanceList", attendanceList);
		
		model.addAttribute("currentYear", targetDay.getYear());				// 년도
		model.addAttribute("currentMonth", targetDay.getMonthValue());		// 월
		model.addAttribute("currentDay", targetDay.getDayOfMonth());				// 일
		
		// [View] /auth/teacher/lecture/attendance/attendanceCalendarByDay.jsp
		return "/auth/teacher/lecture/attendance/attendanceCalendarByDay";
	}
	
	// 오늘 날짜 이동
	@GetMapping(value = "/auth/teacher/lecture/{lectureNo}/attendance/attendanceToday")
	String attencanceToday(@PathVariable(name = "lectureNo") int lectureNo) {
		LocalDate targetDay = LocalDate.now();
		
		int currentYear = targetDay.getYear();
		int currentMonth = targetDay.getMonthValue();
		int currentDay = targetDay.getDayOfMonth();
		
		// [Logger] 오늘 날짜(currentYear, currentMonth, currentDay)
		logger.trace("Today[" + currentYear + "." + currentMonth + "." + currentDay + "]");
		
		// [Redirect] 오늘 날짜의 일별 출석 목록으로 이동
		return "redirect:/auth/teacher/lecture/" + lectureNo + "/attendance/attendanceCalendarByDay/default/" + currentYear + "/" + currentMonth + "/" + currentDay;
	}
}