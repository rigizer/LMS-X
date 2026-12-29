package gd.fintech.lms.student.restcontroller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.student.restservice.StudentQnaRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Tag(name = "학생 질문", description = "질문 첨부파일과 비밀글 확인")
@RestController
@RequiredArgsConstructor
public class StudentQnaRestController {
	private final StudentQnaRestService studentQnaRestService;
	
	// 질문 게시판 첨부파일 다운로드 횟수 증가
	@Operation(summary = "질문 첨부파일 다운로드 횟수 증가")
	@ApiResponse(responseCode = "200", description = "증가한 뒤의 다운로드 횟수", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "첨부파일이 없거나 권한이 없음", content = @Content)
	@PostMapping("/auth/student/lecture/qna/studentQnaFileCount/{questionFileUuid}")
	public int studentQnaFileCount(HttpSession session, @Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "questionFileUuid") String questionFileUuid) {
		return studentQnaRestService.updateQnaFileCount(questionFileUuid, (String)session.getAttribute("loginId"));
	}
	
	// 질문 게시판 첨부파일 한개 삭제
	@Operation(summary = "질문 첨부파일 삭제", description = "저장된 파일도 함께 삭제되며 되돌릴 수 없습니다.")
	@ApiResponse(responseCode = "200", description = "삭제 완료 (본문 없음)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "첨부파일이 없거나 본인의 질문이 아님", content = @Content)
	@PostMapping("/auth/student/lecture/qna/deleteQnaFileOne/{questionFileUuid}")
	public void deleteQnaFileOne(HttpSession session,
			@Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "questionFileUuid") String questionFileUuid) {
		studentQnaRestService.deleteStudentQnaFileOne(questionFileUuid, (String)session.getAttribute("loginId"));
	}
	
	// 질문 비밀글 비밀번호 확인 (맞으면 세션에 기록하여 열람 허용)
	@Operation(summary = "비밀글 비밀번호 확인", description = "맞으면 세션에 기록되어 로그인하는 동안 질문을 열람할 수 있습니다. 이미 확인한 글은 비밀번호와 관계없이 true로 응답합니다.", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"questionPassword"}), schemaProperties = {
			@SchemaProperty(name = "questionPassword", schema = @Schema(type = "string", format = "password", description = "비밀글 비밀번호", accessMode = Schema.AccessMode.WRITE_ONLY))})))
	@ApiResponse(responseCode = "200", description = "비밀번호가 맞으면 true, 아니면 false", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "질문 고유번호가 숫자가 아님", content = @Content)
	@ApiResponse(responseCode = "404", description = "질문이 없거나 수강 중인 강좌의 질문이 아님", content = @Content)
	@ApiResponse(responseCode = "429", description = "10분 동안 같은 질문 10번 또는 전체 100번을 넘게 시도함", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.")))
	@PostMapping("auth/student/lecture/qna/checkQnaPassword/{questionNo}")
	public boolean checkQnaPassword(HttpSession session,
			@Parameter(description = "질문 고유번호", example = "1") @PathVariable(name = "questionNo") int questionNo,
			@Parameter(hidden = true) @RequestParam(name = "questionPassword", defaultValue = "") String questionPassword) {
		return studentQnaRestService.checkQnaPassword(questionNo, session, questionPassword);
	}
}
