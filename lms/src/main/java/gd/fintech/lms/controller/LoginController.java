package gd.fintech.lms.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import gd.fintech.lms.common.CsrfToken;
import gd.fintech.lms.common.LoginLogUtil;
import gd.fintech.lms.service.LoginService;
import gd.fintech.lms.vo.Account;
import gd.fintech.lms.vo.Admin;
import gd.fintech.lms.vo.LoginLog;
import gd.fintech.lms.vo.Manager;
import gd.fintech.lms.vo.Student;
import gd.fintech.lms.vo.Teacher;

@Controller
public class LoginController {
	@Autowired private LoginService loginService;
	
	private static final Logger log = LoggerFactory.getLogger(LoginController.class);

	// 로그인 페이지 이동
	@GetMapping({"/","/login"})
	public String login(HttpSession session) {
		
		// 로그인이 되어 있으면
		if ( session.getAttribute("loginId") != null ) {
			if ( session.getAttribute("loginLevel").equals(1) ) {
				return "redirect:/auth/student/index/1";
			}
			if ( session.getAttribute("loginLevel").equals(2) ) {
				return "redirect:/auth/teacher/index/1";
			}
			if ( session.getAttribute("loginLevel").equals(3) ) {
				return "redirect:/auth/manager/index";
			}
			if ( session.getAttribute("loginLevel").equals(4) ) {
				return "redirect:/auth/admin/index/1";
			}
		}
		return "login";
	}
	
	//로그인 시 확인
	@PostMapping("/login")
	public String login(Account account, HttpSession session, HttpServletRequest req) {
		
		// 아이디, 비밀번호, 권한 확인
		Account loginAccount = loginService.getLoginCheck(account, req.getRemoteAddr()); 
		
		// 로그인 실패 (승인 대기, 휴면, 탈퇴 계정 포함)
		if ( loginAccount == null || !"활성화".equals(loginAccount.getAccountState()) ) {
			return "redirect:/login";
		}
		String accountId = loginAccount.getAccountId();
		int accountLevel = loginAccount.getAccountLevel();
		
		// 이름과 이미지까지 모두 조회한 뒤에 세션에 저장
		String loginName = getLoginName(accountId, accountLevel);
		if ( loginName == null ) {
			return "redirect:/login";
		}
		String loginImage = loginService.getLoginImage(accountId);
		
		// 로그인 기록 생성
		LoginLog loginLog = new LoginLog();
		loginLog.setAccountId(accountId);
		loginLog.setLoginLogBrowser(LoginLogUtil.getClientBrowser(req));
		loginLog.setLoginLogIp(LoginLogUtil.getClientIp(req));
		loginLog.setLoginLogOs(LoginLogUtil.getClientOs(req));
		loginService.insertLoginLog(loginLog);
		
		// 로그인 전에 쓰던 세션 번호는 다시 사용하지 않음
		if ( session.getAttribute("loginId") != null ) {
			session.invalidate();
			session = req.getSession(true);
		} else {
			req.changeSessionId();
			CsrfToken.renew(session);
		}
		session.setAttribute("loginLevel", accountLevel);
		session.setAttribute("loginName", loginName);
		session.setAttribute("loginImage", loginImage == null ? "default.png" : loginImage);
		session.setAttribute("loginId", accountId);
		
		return login(session);
	}
	
	// 권한에 맞는 이름 조회
	private String getLoginName(String accountId, int accountLevel) {
		if ( accountLevel == 1 ) {
			Student student = loginService.getStudentName(accountId);
			return student == null ? null : student.getStudentName();
		}
		if ( accountLevel == 2 ) {
			Teacher teacher = loginService.getTeacherName(accountId);
			return teacher == null ? null : teacher.getTeacherName();
		}
		if ( accountLevel == 3 ) {
			Manager manager = loginService.getManagerName(accountId);
			return manager == null ? null : manager.getManagerName();
		}
		if ( accountLevel == 4 ) {
			Admin admin = loginService.getAdminName(accountId);
			return admin == null ? null : admin.getAdminName();
		}
		return null;
	}
	
	//로그아웃
	@PostMapping("/auth/logout")
	public String logout(HttpSession session) {
		// System.out.println("로그아웃");
		log.debug("로그아웃");
		
		// session데이터 삭제
		session.invalidate(); 
		return "redirect:/login";
	}
}
