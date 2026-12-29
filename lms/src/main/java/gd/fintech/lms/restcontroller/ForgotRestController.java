package gd.fintech.lms.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.common.RequestLimiter;
import gd.fintech.lms.restservice.ForgotRestService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class ForgotRestController {
	@Autowired private ForgotRestService forgotRestService;
	@Autowired private RequestLimiter requestLimiter;
	
	// 학생 정보 찾기
	@PostMapping("/student/forgotCheck")
	public String selectStudent(@RequestParam(name="email") String email,
								@RequestParam(name="name") String name,
								@RequestParam(name="phone") String phone,
								HttpServletRequest request) {
		requestLimiter.checkForgot(request.getRemoteAddr());
		
		return forgotRestService.selectStudent(email, name, phone);
	}
	// 강사 정보 찾기
	@PostMapping("/teacher/forgotCheck")
	public String selectTeacher(@RequestParam(name="email") String email,
								@RequestParam(name="name") String name,
								@RequestParam(name="phone") String phone,
								HttpServletRequest request) {
		requestLimiter.checkForgot(request.getRemoteAddr());
		
		return forgotRestService.selectTeacher(email, name, phone);
	}
	// 운영자 정보 찾기
	@PostMapping("/manager/forgotCheck")
	public String selectManager(@RequestParam(name="email") String email,
								@RequestParam(name="name") String name,
								@RequestParam(name="phone") String phone,
								HttpServletRequest request) {
		requestLimiter.checkForgot(request.getRemoteAddr());
		
		return forgotRestService.selectManager(email, name, phone);
	}
}
