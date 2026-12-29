package gd.fintech.lms;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.mapper.AccessMapper;

// /auth/** 요청의 계정 상태와 강좌 권한 확인 (역할 확인은 필터에서 처리)
@Component
public class AccessInterceptor implements HandlerInterceptor {
	@Autowired private AccessMapper accessMapper;
	
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
		HttpSession session = request.getSession();
		String loginId = (String)session.getAttribute("loginId");
		int loginLevel = session.getAttribute("loginLevel") instanceof Integer level ? level : 0;
		
		// 로그인한 뒤에 탈퇴, 휴면 처리된 계정은 로그아웃
		if (!accessMapper.isActiveAccount(loginId, loginLevel)) {
			session.invalidate();
			response.sendRedirect(request.getContextPath() + "/login");
			return false;
		}
		
		// 주소에 {lectureNo}가 있으면 강사는 담당 강좌, 학생은 수강이 승인된 강좌만 허용
		Integer lectureNo = getLectureNo(request);
		if (lectureNo != null && loginLevel == 2) {
			Access.check(accessMapper.isLectureTeacher(lectureNo, loginId));
		}
		// 수강 신청 내역(classOne)은 승인 전에도 볼 수 있고, 본인 내역만 조회됨
		if (lectureNo != null && loginLevel == 1 && !getPattern(request).endsWith("/classOne/{lectureNo}")) {
			Access.check(accessMapper.isLectureStudent(lectureNo, loginId));
		}
		return true;
	}
	
	// 컨트롤러와 다르게 해석되지 않도록 일반적인 숫자 형식만 허용
	private Integer getLectureNo(HttpServletRequest request) {
		Map<?, ?> variables = (Map<?, ?>)request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
		Object lectureNo = variables == null ? null : variables.get("lectureNo");
		if (lectureNo == null) {
			return null;
		}
		return Access.found(lectureNo.toString().matches("[1-9][0-9]{0,8}") ? Integer.valueOf(lectureNo.toString()) : null);
	}
	
	private String getPattern(HttpServletRequest request) {
		return String.valueOf(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE));
	}
}
