package gd.fintech.lms.student.restcontroller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.student.restservice.StudentSyllabusRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Tag(name = "학생 강의계획서", description = "수강 중인 강좌의 강의계획서")
@RestController
@RequiredArgsConstructor
public class StudentSyllabusRestController {
	private final StudentSyllabusRestService studentSyllabusRestService;
	
	// 강의 계획서 첨부파일 다운로드 횟수 증가
	@Operation(summary = "강의계획서 다운로드 횟수 증가")
	@ApiResponse(responseCode = "200", description = "증가한 뒤의 다운로드 횟수", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "첨부파일이 없거나 권한이 없음", content = @Content)
	@PostMapping("/auth/student/lecture/syllabus/studentSyllabusFileCount/{syllabusFileUuid}")
	public int studentSyllabusFileCount(HttpSession session, @Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "syllabusFileUuid") String syllabusFileUuid) {
		return studentSyllabusRestService.updateSyllabusFileCount(syllabusFileUuid, (String)session.getAttribute("loginId"));
	}

}
