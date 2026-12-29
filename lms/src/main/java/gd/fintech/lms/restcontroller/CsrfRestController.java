package gd.fintech.lms.restcontroller;

import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.common.CsrfToken;
import gd.fintech.lms.swagger.ResponseSchema.CsrfTokenItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;

@Tag(name = "요청 토큰", description = "저장, 삭제 요청에 필요한 토큰")
@RestController
public class CsrfRestController {
	
	// 열어 둔 화면이 사용할 현재 토큰 (뒤로 가기, 다른 탭의 로그인, 세션 만료 후에 사용)
	@Operation(summary = "요청 토큰 조회")
	@ApiResponse(responseCode = "200", description = "현재 세션의 토큰 (세션이 없으면 새로 생성)", content = @Content(mediaType = "application/json", schema = @Schema(implementation = CsrfTokenItem.class)))
	@GetMapping("/csrfToken")
	public ResponseEntity<Map<String, String>> csrfToken(HttpSession session) {
		String loginId = (String)session.getAttribute("loginId");
		return ResponseEntity.ok()
				.cacheControl(CacheControl.noStore())
				.body(Map.of("token", (String)session.getAttribute(CsrfToken.NAME), "loginId", loginId == null ? "" : loginId));
	}
}
