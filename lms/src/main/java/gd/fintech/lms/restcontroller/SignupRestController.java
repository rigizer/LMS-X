package gd.fintech.lms.restcontroller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.common.RequestLimiter;
import gd.fintech.lms.restservice.SignupRestService;
import gd.fintech.lms.vo.Address;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Tag(name = "회원가입", description = "주소 검색과 중복 확인")
@RestController
@RequiredArgsConstructor
public class SignupRestController {
	private final SignupRestService signupRestService;
	private final RequestLimiter requestLimiter;

	// 도로명으로 주소찾기
	@Operation(summary = "도로명으로 주소 검색", description = "건물번호를 지정하지 않으려면 null을 문자 그대로 입력합니다.")
	@ApiResponse(responseCode = "200", description = "입력한 도로명으로 시작하는 주소 (결과가 없으면 빈 목록)", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Address.class))))
	@GetMapping("/signup/address/{street}/{building1}/{building2}")
	public List<Address> selectAddress(@Parameter(description = "도로명", example = "단풍나무로") @PathVariable(name="street") String street,
									   @Parameter(description = "건물번호 본번 (없으면 null)", example = "null") @PathVariable(name="building1") String building1,
									   @Parameter(description = "건물번호 부번 (없으면 null)", example = "null") @PathVariable(name="building2") String building2){
		
		Address address = new Address();
		address.setStreet(street);
		address.setBuilding1(building1);
		address.setBuilding2(building2);
		

		return signupRestService.getAddress(address);
		
	}
	// 아이디 중복 체크
	@Operation(summary = "아이디 중복 확인", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"accountId"}), schemaProperties = {
			@SchemaProperty(name = "accountId", schema = @Schema(type = "string", description = "확인할 아이디", example = "student01"))})))
	@ApiResponse(responseCode = "200", description = "사용할 수 있으면 문자열 true, 이미 있으면 false", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "true")))
	@ApiResponse(responseCode = "429", description = "같은 IP에서 10분 동안 100번을 넘게 요청함 (아이디, 이메일 확인 합산)", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.")))
	@PostMapping("/signup/accountIdCheck")
	public String selectAccountId(@Parameter(hidden = true) @RequestParam(name="accountId") String accountId, HttpServletRequest request) {
		requestLimiter.checkDuplicate(request.getRemoteAddr());
		
		return signupRestService.checkAccountId(accountId);
	}
	// 이메일 중복 체크
	@Operation(summary = "이메일 중복 확인", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"email"}), schemaProperties = {
			@SchemaProperty(name = "email", schema = @Schema(type = "string", description = "확인할 이메일", example = "student01@example.com"))})))
	@ApiResponse(responseCode = "200", description = "사용할 수 있으면 문자열 true, 이미 있으면 false (승인 대기 포함)", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "true")))
	@ApiResponse(responseCode = "429", description = "같은 IP에서 10분 동안 100번을 넘게 요청함 (아이디, 이메일 확인 합산)", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.")))
	@PostMapping("/signup/emailCheck")
	public String selectEmail(@Parameter(hidden = true) @RequestParam(name="email") String email, HttpServletRequest request) {
		requestLimiter.checkDuplicate(request.getRemoteAddr());
		
		return signupRestService.checkEmail(email);
	}
}
