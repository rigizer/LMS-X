package gd.fintech.lms.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.LoginSessions;
import gd.fintech.lms.restservice.PwUpdateRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Tag(name = "비밀번호 변경", description = "로그인한 계정의 비밀번호 변경")
@RestController
public class PwUpdateRestController {
	@Autowired private PwUpdateRestService pwUpdateRestService;
	@Autowired private LoginSessions loginSessions;
	
	// 비밀번호 변경 (현재 비밀번호가 다르면 false)
	@Operation(summary = "비밀번호 변경", description = "변경하면 같은 계정의 다른 로그인은 모두 해제됩니다. 실패가 반복되면(10분 동안 같은 계정과 IP 10번 또는 같은 IP 100번) 현재 비밀번호가 맞아도 false로 응답합니다.", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"nowPw", "nextPw"}), schemaProperties = {
			@SchemaProperty(name = "nowPw", schema = @Schema(type = "string", format = "password", description = "현재 비밀번호", accessMode = Schema.AccessMode.WRITE_ONLY)),
			@SchemaProperty(name = "nextPw", schema = @Schema(type = "string", format = "password", description = "새 비밀번호 (영문과 숫자를 포함한 8~18자)", accessMode = Schema.AccessMode.WRITE_ONLY))})))
	@ApiResponse(responseCode = "200", description = "변경했으면 true, 현재 비밀번호가 맞지 않으면 false", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "새 비밀번호가 규칙에 맞지 않음", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "비밀번호는 영문과 숫자를 포함해 8~18자로 입력해 주세요.")))
	@PostMapping("/auth/pwUpdate/updatePw")
	public boolean updateAccountPw(HttpSession session, HttpServletRequest request,
			@Parameter(hidden = true) @RequestParam(name = "nowPw") String nowPw,
			@Parameter(hidden = true) @RequestParam(name = "nextPw") String nextPw) {
		String accountId = (String)session.getAttribute("loginId");
		
		if (!pwUpdateRestService.updatePassword(accountId, nowPw, nextPw, request.getRemoteAddr())) {
			return false;
		}
		// 다른 곳의 로그인은 끊고 현재 세션은 번호만 변경
		loginSessions.closeOthers(accountId, session);
		request.changeSessionId();
		return true;
	}
}
