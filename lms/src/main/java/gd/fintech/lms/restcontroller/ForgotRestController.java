package gd.fintech.lms.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.common.RequestLimiter;
import gd.fintech.lms.restservice.ForgotRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@Tag(name = "비밀번호 찾기", description = "비밀번호를 찾기 전 회원 정보 확인")
@RestController
public class ForgotRestController {
	@Autowired private ForgotRestService forgotRestService;
	@Autowired private RequestLimiter requestLimiter;
	
	// 학생 정보 찾기
	@Operation(summary = "학생 정보 확인", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"email", "name", "phone"}), schemaProperties = {
			@SchemaProperty(name = "email", schema = @Schema(type = "string", description = "이메일", example = "student01@example.com")),
			@SchemaProperty(name = "name", schema = @Schema(type = "string", description = "이름", example = "홍길동")),
			@SchemaProperty(name = "phone", schema = @Schema(type = "string", description = "연락처", example = "010-0000-0000"))})))
	@ApiResponse(responseCode = "200", description = "일치하는 회원이 있으면 문자열 ture (true가 아님), 없으면 false", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "ture")))
	@ApiResponse(responseCode = "429", description = "같은 IP에서 10분 동안 20번을 넘게 요청함 (학생, 강사, 운영자 합산)", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.")))
	@PostMapping("/student/forgotCheck")
	public String selectStudent(@Parameter(hidden = true) @RequestParam(name="email") String email,
								@Parameter(hidden = true) @RequestParam(name="name") String name,
								@Parameter(hidden = true) @RequestParam(name="phone") String phone,
								HttpServletRequest request) {
		requestLimiter.checkForgot(request.getRemoteAddr());
		
		return forgotRestService.selectStudent(email, name, phone);
	}
	// 강사 정보 찾기
	@Operation(summary = "강사 정보 확인", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"email", "name", "phone"}), schemaProperties = {
			@SchemaProperty(name = "email", schema = @Schema(type = "string", description = "이메일", example = "teacher01@example.com")),
			@SchemaProperty(name = "name", schema = @Schema(type = "string", description = "이름", example = "홍길동")),
			@SchemaProperty(name = "phone", schema = @Schema(type = "string", description = "연락처", example = "010-0000-0000"))})))
	@ApiResponse(responseCode = "200", description = "일치하는 회원이 있으면 문자열 ture (true가 아님), 없으면 false", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "ture")))
	@ApiResponse(responseCode = "429", description = "같은 IP에서 10분 동안 20번을 넘게 요청함 (학생, 강사, 운영자 합산)", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.")))
	@PostMapping("/teacher/forgotCheck")
	public String selectTeacher(@Parameter(hidden = true) @RequestParam(name="email") String email,
								@Parameter(hidden = true) @RequestParam(name="name") String name,
								@Parameter(hidden = true) @RequestParam(name="phone") String phone,
								HttpServletRequest request) {
		requestLimiter.checkForgot(request.getRemoteAddr());
		
		return forgotRestService.selectTeacher(email, name, phone);
	}
	// 운영자 정보 찾기
	@Operation(summary = "운영자 정보 확인", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"email", "name", "phone"}), schemaProperties = {
			@SchemaProperty(name = "email", schema = @Schema(type = "string", description = "이메일", example = "manager01@example.com")),
			@SchemaProperty(name = "name", schema = @Schema(type = "string", description = "이름", example = "홍길동")),
			@SchemaProperty(name = "phone", schema = @Schema(type = "string", description = "연락처", example = "010-0000-0000"))})))
	@ApiResponse(responseCode = "200", description = "일치하는 회원이 있으면 문자열 ture (true가 아님), 없으면 false", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "ture")))
	@ApiResponse(responseCode = "429", description = "같은 IP에서 10분 동안 20번을 넘게 요청함 (학생, 강사, 운영자 합산)", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.")))
	@PostMapping("/manager/forgotCheck")
	public String selectManager(@Parameter(hidden = true) @RequestParam(name="email") String email,
								@Parameter(hidden = true) @RequestParam(name="name") String name,
								@Parameter(hidden = true) @RequestParam(name="phone") String phone,
								HttpServletRequest request) {
		requestLimiter.checkForgot(request.getRemoteAddr());
		
		return forgotRestService.selectManager(email, name, phone);
	}
}
