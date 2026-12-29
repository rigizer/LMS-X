package gd.fintech.lms.student.restcontroller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.student.restservice.StudentTestRestService;
import gd.fintech.lms.vo.Answersheet;
import gd.fintech.lms.swagger.ResponseSchema.ErrorItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Tag(name = "학생 평가", description = "객관식 평가 답안 제출")
@RestController
@RequiredArgsConstructor
public class StudentTestRestController {
	private final StudentTestRestService studentTestRestService;
	
	// 이미 해당 문제의 답안을 제출 했는지
	@Operation(summary = "답안 제출 여부 확인", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"multiplechoiceNo"}), schemaProperties = {
			@SchemaProperty(name = "multiplechoiceNo", schema = @Schema(type = "integer", description = "객관식 문제 고유번호", example = "1"))})))
	@ApiResponse(responseCode = "200", description = "이미 답안을 제출한 문제이면 true, 아니면 false", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "문제 고유번호가 숫자가 아님", content = @Content)
	@PostMapping("auth/student/lecture/test/selectCheckAnswersheet")
	public boolean selectCheckAnswersheet(@Parameter(hidden = true) Answersheet answersheet, ServletRequest request) {
		// 세션에서 id 가져오기		
		HttpSession session = ((HttpServletRequest)request).getSession();	
		String accountId = (String)session.getAttribute("loginId");
		
		answersheet.setAccountId(accountId);
		
		// 이미 제출 햇을시
		if(studentTestRestService.selectCheckAnswersheet(answersheet) > 0) {
			return true;
		}
		
		// 제출 안했을시
		return false;
	}
	
	// 해당 문제의 답안을 제출함
	@Operation(summary = "답안 제출", description = "정답 여부에 따라 점수도 함께 반영됩니다.", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"multiplechoiceNo", "answerSelect"}), schemaProperties = {
			@SchemaProperty(name = "multiplechoiceNo", schema = @Schema(type = "integer", description = "객관식 문제 고유번호", example = "1")),
			@SchemaProperty(name = "answerSelect", schema = @Schema(type = "string", description = "선택한 보기 번호", allowableValues = {"1", "2", "3", "4", "5"}, example = "1"))})))
	@ApiResponse(responseCode = "200", description = "제출 완료 (본문 없음)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "문제 고유번호가 숫자가 아니거나 보기 번호가 올바르지 않음", content = {@Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "보기 번호가 올바르지 않습니다.")),
			@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorItem.class))})
	@ApiResponse(responseCode = "403", description = "평가 기간이 아니거나 수강 중인 강좌의 문제가 아님", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "평가 기간이 아닙니다.")))
	@ApiResponse(responseCode = "409", description = "이미 답안을 제출한 문제", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "이미 답안을 제출한 문제입니다. 답을 다시 선택해 주세요.")))
	@PostMapping("auth/student/lecture/test/insertAnswersheet")
	public void insertAnswersheet(@Parameter(hidden = true) Answersheet answersheet, ServletRequest request) {
		
		// 세션에서 id 가져오기		
		HttpSession session = ((HttpServletRequest)request).getSession();	
		String accountId = (String)session.getAttribute("loginId");
		
		answersheet.setAccountId(accountId);
		
		studentTestRestService.insertAnswersheet(answersheet);
	}
	
	// 해당 문제의 답안을 수정함
	@Operation(summary = "답안 수정", description = "정답 여부에 따라 점수도 함께 반영됩니다.", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"multiplechoiceNo", "answerSelect"}), schemaProperties = {
			@SchemaProperty(name = "multiplechoiceNo", schema = @Schema(type = "integer", description = "객관식 문제 고유번호", example = "1")),
			@SchemaProperty(name = "answerSelect", schema = @Schema(type = "string", description = "선택한 보기 번호", allowableValues = {"1", "2", "3", "4", "5"}, example = "1"))})))
	@ApiResponse(responseCode = "200", description = "수정 완료 (본문 없음)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "문제 고유번호가 숫자가 아니거나 보기 번호가 올바르지 않음", content = {@Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "보기 번호가 올바르지 않습니다.")),
			@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorItem.class))})
	@ApiResponse(responseCode = "403", description = "평가 기간이 아니거나 수강 중인 강좌의 문제가 아님", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "평가 기간이 아닙니다.")))
	@ApiResponse(responseCode = "404", description = "제출한 답안이 없음", content = @Content)
	@PostMapping("auth/student/lecture/test/updateAnswersheet")
	public void updateAnswersheet(@Parameter(hidden = true) Answersheet answersheet, ServletRequest request) {

		// 세션에서 id 가져오기		
		HttpSession session = ((HttpServletRequest)request).getSession();	
		String accountId = (String)session.getAttribute("loginId");
		
		answersheet.setAccountId(accountId);
		
		studentTestRestService.updateAnswersheet(answersheet);
	}
	
	// 문제를 다 풀었는지
	@Operation(summary = "모든 문제의 답안 제출 여부 확인")
	@ApiResponse(responseCode = "200", description = "모든 문제의 답안을 제출했으면 true, 아니면 false", useReturnTypeSchema = true)
	@PostMapping("auth/student/lecture/test/selectCheckTestFinish/{lectureNo}")
	public boolean selectCheckTestFinish(ServletRequest request,
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo") int lectureNo) {
		// 세션에서 id 가져오기		
		HttpSession session = ((HttpServletRequest)request).getSession();	
		String accountId = (String)session.getAttribute("loginId");
		
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("lectureNo", lectureNo);
		map.put("accountId", accountId);
		
		// 문제를 다 풀었을시
		if(studentTestRestService.selectCheckTestFinish(map) == 0) {
			return true;
		}
		
		// 문제를 다 안풀었을시
		return false;		
	}
	
	// 시험이 제출기간인지
	@Operation(summary = "평가 기간 확인")
	@ApiResponse(responseCode = "200", description = "평가 기간이면 true, 아니거나 평가가 없으면 false", useReturnTypeSchema = true)
	@PostMapping("auth/student/lecture/test/selectCheckTestDate/{lectureNo}")
	public boolean selectCheckTestDate(@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo") int lectureNo) {
		// 제출 기간이 아닐경우
		if(studentTestRestService.selectCheckTestDate(lectureNo) == 0) {
			return false;
		}
		
		// 제출 기간일 경우
		return true;	
	}
}
