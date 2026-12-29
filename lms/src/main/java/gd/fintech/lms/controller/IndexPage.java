package gd.fintech.lms.controller;

import jakarta.servlet.http.HttpSession;

// 로그인한 사용자의 첫 화면
final class IndexPage {
	
	private IndexPage() {
	}
	
	// 로그인 상태이면 session에 들어 있는 loginLevel에 따라 index페이지로 이동, 아니면 guestPage 표시
	static String redirectOr(HttpSession session, String guestPage) {
		if (session.getAttribute("loginId") == null) {
			return guestPage;
		}
		return switch ((Integer)session.getAttribute("loginLevel")) {
			case 1 -> "redirect:/auth/student/index/1";
			case 2 -> "redirect:/auth/teacher/index/1";
			case 3 -> "redirect:/auth/manager/index";
			case 4 -> "redirect:/auth/admin/index/1";
			default -> guestPage;
		};
	}
}
