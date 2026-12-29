package gd.fintech.lms.restcontroller;

import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.common.CsrfToken;
import jakarta.servlet.http.HttpSession;

@RestController
public class CsrfRestController {
	
	// 열어 둔 화면이 사용할 현재 토큰 (뒤로 가기, 다른 탭의 로그인, 세션 만료 후에 사용)
	@GetMapping("/csrfToken")
	public ResponseEntity<Map<String, String>> csrfToken(HttpSession session) {
		String loginId = (String)session.getAttribute("loginId");
		return ResponseEntity.ok()
				.cacheControl(CacheControl.noStore())
				.body(Map.of("token", (String)session.getAttribute(CsrfToken.NAME), "loginId", loginId == null ? "" : loginId));
	}
}
