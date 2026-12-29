package gd.fintech.lms.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpSession;

// 화면에서 보낸 요청인지 확인하는 세션별 토큰
public final class CsrfToken {
	// 세션에 보관하는 이름 (JSP에서 ${csrfToken}으로 사용)
	public static final String NAME = "csrfToken";
	// 폼의 입력 이름과 비동기 요청의 헤더 이름
	public static final String PARAMETER = "_csrf";
	public static final String HEADER = "X-CSRF-Token";
	
	private static final SecureRandom RANDOM = new SecureRandom();
	
	private CsrfToken() {
	}
	
	// 새 토큰 저장 (세션을 만들 때와 로그인할 때)
	public static void renew(HttpSession session) {
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		session.setAttribute(NAME, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
	}
	
	// 걸리는 시간으로 값을 추측할 수 없도록 MessageDigest로 비교
	public static boolean matches(HttpSession session, String token) {
		return session != null && token != null && session.getAttribute(NAME) instanceof String saved
				&& MessageDigest.isEqual(saved.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
	}
}
