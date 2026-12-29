package gd.fintech.lms.common;

import jakarta.servlet.http.HttpServletRequest;

public class LoginLogUtil {

	// 사용자 브라우저 구하기
	public static String getClientBrowser(HttpServletRequest req) {
		String browser = "";
		String browserInfo = req.getHeader("User-Agent"); // 사용자 User-Agent 값 얻기 
		// 익스플로러
		if (browserInfo != null) { 
			if (browserInfo.contains("Trident")) {
				browser = "Internet Explorer";
			// 엣지
			} else if (browserInfo.contains("Edg")) {
				browser = "Edge";
			// 크롬
			} else if (browserInfo.contains("Chrome")) {
				browser = "Chrome";
			// 파이어 폭스
			} else if (browserInfo.contains("Firefox")) {
				browser = "Firefox";
			// 사파리
			} else if (browserInfo.contains("Safari")) {
				browser = "Safari";
			// 오페라
			} else if (browserInfo.contains("Opera")) {
				browser = "Opera";
			} else {
				browser = "알 수 없는 브라우저";
			}
		}

		return browser; 
	}		
	
	// 사용자 ip 구하기
	// 프록시가 전달한 주소는 서버 설정(APP_FORWARD_HEADERS)으로만 처리하고, 요청 헤더를 직접 읽지 않음
	public static String getClientIp(HttpServletRequest req) {
		return req.getRemoteAddr();
	}
	
	// 사용자 운영체제 구하기
	public static String getClientOs(HttpServletRequest req) {
		String os = "";
		String clientOs = req.getHeader("User-Agent");
		if (clientOs == null) {
			return "알 수 없는 운영체제";
		}
		if (clientOs.contains("iPhone") && clientOs.contains("Mobile")) {  // 모바일 - 아이폰
			os = "iPhone"; 
		} else if (clientOs.contains("Android") && clientOs.contains("Mobile")) {  // 모바일 - 안드로이드
			os = "Android"; 
		} else if (clientOs.contains("NT 10.0")) {
			os = "Windows 10";
		} else if (clientOs.contains("NT 7.0")) {
			os = "Windows 7";
		} else if (clientOs.contains("NT 6.0")) {
			os = "Windows Vista/Server 2008";
		} else if (clientOs.contains("NT 5.2")) {
			os = "Windows Server 2003";
		} else if (clientOs.contains("NT 5.1")) {
			os = "Windows XP";
		} else if (clientOs.contains("NT 5.0")) {
			os = "Windows 2000";
		} else if (clientOs.contains("NT")) {
			os = "Windows NT";
		} else if (clientOs.contains("NT 9x 4.90")) {
			os = "Windows Me";
		} else if (clientOs.contains("98")) {
			os = "Windows 98";
		} else if (clientOs.contains("95")) {
			os = "Windows 95";
		} else if (clientOs.contains("Win16")) {
			os = "Windows 3.x";
		} else if (clientOs.contains("Windows")) {
			os = "Windows";
		} else if (clientOs.contains("Linux")) {
			os = "Linux";
		} else if (clientOs.contains("Macintosh")) {
			os = "Macintosh";
		} else {
			os = "알 수 없는 운영체제";
		}
		return os;
	}
}

