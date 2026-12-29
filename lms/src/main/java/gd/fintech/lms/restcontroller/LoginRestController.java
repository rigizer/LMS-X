package gd.fintech.lms.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.restservice.LoginRestService;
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

@Tag(name = "로그인", description = "로그인 전 계정 상태 확인과 로그아웃")
@RestController
public class LoginRestController {
	@Autowired private LoginRestService loginRestService;
	@Operation(summary = "계정 상태 확인", description = "로그인하지는 않습니다. 실패가 반복되면(10분 동안 같은 계정과 IP 10번 또는 같은 IP 100번) 비밀번호가 맞아도 none으로 응답합니다.", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"accountId", "accountPw", "accountLevel"}), schemaProperties = {
			@SchemaProperty(name = "accountId", schema = @Schema(type = "string", description = "아이디", example = "student01")),
			@SchemaProperty(name = "accountPw", schema = @Schema(type = "string", format = "password", description = "비밀번호", accessMode = Schema.AccessMode.WRITE_ONLY)),
			@SchemaProperty(name = "accountLevel", schema = @Schema(type = "integer", description = "권한 (1: 학생, 2: 강사, 3: 운영자, 4: 관리자)", allowableValues = {"1", "2", "3", "4"}, example = "1"))})))
	@ApiResponse(responseCode = "200", description = "active(활성화), wait(승인 대기), dormant(휴면), secession(탈퇴), none(아이디, 비밀번호, 권한이 맞지 않음)", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "active")))
	@ApiResponse(responseCode = "400", description = "권한이 숫자가 아니거나 필수 값이 없음", content = @Content)
	@PostMapping("/login/stateCheck")
	public String loginStateCheck(@Parameter(hidden = true) @RequestParam(name="accountId") String accountId,
								  @Parameter(hidden = true) @RequestParam(name="accountPw") String accountPw,
								  @Parameter(hidden = true) @RequestParam(name="accountLevel") int accountLevel,
								  HttpServletRequest request) {
		return loginRestService.CheckAccountState(accountId, accountPw, accountLevel, request.getRemoteAddr());
	}

	//로그아웃
	@Operation(summary = "로그아웃", description = "현재 세션을 삭제합니다. 관리자 전용 설정에서는 이후 문서를 다시 열 수 없습니다.")
	@ApiResponse(responseCode = "200", description = "로그아웃 완료 (본문 없음)", useReturnTypeSchema = true)
	@PostMapping("/auth/Restlogout")
	public void logout(HttpSession session) {
		// session데이터 삭제
		session.invalidate(); 
	}
}
