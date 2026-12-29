package gd.fintech.lms.controller;
import java.io.UnsupportedEncodingException;
import java.security.SecureRandom;
import java.util.Date;
import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import gd.fintech.lms.LoginSessions;
import gd.fintech.lms.common.RequestLimiter;
import gd.fintech.lms.service.ForgotService;
import gd.fintech.lms.vo.Manager;
import gd.fintech.lms.vo.Student;
import gd.fintech.lms.vo.Teacher;

@Controller
public class ForgotController {
	@Autowired private ForgotService forgotService;
	@Autowired private LoginSessions loginSessions;
	@Autowired private RequestLimiter requestLimiter;
	private static final Logger log = LoggerFactory.getLogger(ForgotController.class);
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final int PASSWORD_LENGTH = 12;
	
	// 메일 발송 설정 (환경변수 LMS_MAIL_*)
	@Value("${lms.mail.host}") private String mailHost;
	@Value("${lms.mail.port}") private String mailPort;
	@Value("${lms.mail.username}") private String mailUsername;
	@Value("${lms.mail.password}") private String mailPassword;
	@Value("${lms.mail.from}") private String mailFrom;
	@Value("${lms.mail.from-name}") private String mailFromName;
	
	// 학생 아이디 및 비밀번호 찾기
	@GetMapping("/student/forgotIdAndPassword")
	public String studentAccountMailSend(HttpSession session) {
		// 로그인일 때  접속 차단
		if ( session.getAttribute("loginId") != null ) {
			// session에 들어 있는 loginLevel에 따라 index페이지 이동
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
		return "studentForgotIdAndPassword";
	}
	// 강사 아이디 및 비밀번호 찾기
	@GetMapping("/teacher/forgotIdAndPassword")
	public String teacherAccountMailSend(HttpSession session) {
		// 로그인일 때  접속 차단
		if ( session.getAttribute("loginId") != null ) {
			// session에 들어 있는 loginLevel에 따라 index페이지 이동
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
		return "teacherForgotIdAndPassword";
	}
	// 운영자 아이디 및 비밀번호 찾기
	@GetMapping("/manager/forgotIdAndPassword")
	public String managerAccountMailSend(HttpSession session) {
		// 로그인일 때  접속 차단
		if ( session.getAttribute("loginId") != null ) {
			// session에 들어 있는 loginLevel에 따라 index페이지 이동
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
		return "managerForgotIdAndPassword";
	}
	
	@PostMapping("/forgotIdAndPassword")
	public String accountMailSend(@RequestParam(name="name") String name,
								  @RequestParam(name="email") String email,
								  @RequestParam(name="phone") String phone,
								  @RequestParam(name="level") int level,
								  HttpServletRequest request) {
		requestLimiter.checkForgotMail(request.getRemoteAddr());
		
		String accountId = null;
		String accountName = null;
		
		// 이메일과 아이디 찾기
		if(level == 1 ) {
			Student student = forgotService.GetStudent(email, name, phone);
			if (student != null) {
				email = student.getStudentEmail();
				accountId = student.getStudentId();
				accountName = student.getStudentName();
			}
		}
		if(level == 2 ) {
			Teacher teacher = forgotService.GetTeacher(email, name, phone);
			if (teacher != null) {
				email = teacher.getTeacherEmail();
				accountId = teacher.getTeacherId();
				accountName = teacher.getTeacherName();
			}
		}
		if(level == 3 ) {
			Manager manager = forgotService.GetManager(email, name, phone);
			if (manager != null) {
				email = manager.getManagerEmail();
				accountId = manager.getManagerId();
				accountName = manager.getManagerName();
			}
		}
		// 일치하는 회원이 없는 경우
		if (accountId == null) {
			return "redirect:/";
		}
		
		requestLimiter.checkForgotAccount(accountId);
		
		// 메일을 보낸 뒤에만 비밀번호 변경
		String pw = createPassword();
		if (sendPasswordMail(email, accountId, accountName, pw)) {
			forgotService.updateAccountPassword(accountId, pw);
			loginSessions.closeOthers(accountId, null);
		}
		
		return "redirect:/";
	}
	
	// 임시 비밀번호 생성 (헷갈리기 쉬운 글자는 제외)
	private static String createPassword() {
		String letters = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz";
		String numbers = "23456789";
		while (true) {
			StringBuilder password = new StringBuilder();
			for (int i = 0; i < PASSWORD_LENGTH; i++) {
				password.append((letters + numbers).charAt(RANDOM.nextInt(letters.length() + numbers.length())));
			}
			// 영문과 숫자를 모두 포함
			if (password.chars().anyMatch(Character::isDigit) && password.chars().anyMatch(Character::isLetter)) {
				return password.toString();
			}
		}
	}
	
	// 아이디 뒤 4자리를 *로 변경 (짧은 아이디는 첫 글자만 표시)
	private static String maskAccountId(String accountId) {
		int visible = Math.max(accountId.length() - 4, Math.min(accountId.length(), 1));
		return accountId.substring(0, visible) + "****";
	}
	
	// 임시 비밀번호 메일 발송, 성공하면 true
	private boolean sendPasswordMail(String email, String accountId, String accountName, String pw) {
		Properties prop = new Properties();
		prop.put("mail.smtp.starttls.enable", "true");
		prop.put("mail.smtp.host", mailHost);
		prop.put("mail.smtp.auth", "true");
		prop.put("mail.smtp.port", mailPort);
		prop.put("mail.smtp.connectiontimeout", "10000");
		prop.put("mail.smtp.timeout", "10000");
		prop.put("mail.smtp.writetimeout", "10000");
		
		Authenticator auth = new Authenticator() {
			@Override
			protected PasswordAuthentication getPasswordAuthentication() {
				return new PasswordAuthentication(mailUsername, mailPassword);
			}
		};
		
		MimeMessage msg = new MimeMessage(Session.getInstance(prop, auth));
		accountId = maskAccountId(accountId);
		
		try {
		    msg.setSentDate(new Date());
		    
		    msg.setFrom(new InternetAddress(mailFrom, mailFromName));
			InternetAddress to = new InternetAddress(email);   
			msg.setRecipient(Message.RecipientType.TO, to);            
			msg.setSubject("안녕하세요!"+accountName+"님 LMSX 입니다.", "UTF-8");            
			msg.setText("안녕하세요."+accountName+"님 비밀번호가 변경되었습니다."+"\n 아이디 : "+accountId+ "\n 비밀번호 : "+ pw, "UTF-8");            
			          
		    Transport.send(msg);
		    return true;
		} catch (MessagingException | UnsupportedEncodingException e) {
			// 메일 주소가 포함될 수 있어 예외 종류만 기록
			log.warn("비밀번호 찾기 메일 발송 실패 [{}]", e.getClass().getSimpleName());
			return false;
		}
	}
}
