package gd.fintech.lms.student.restcontroller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.student.restservice.StudentLectureArchiveRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Tag(name = "학생 자료실", description = "수강 중인 강좌의 자료실")
@RestController
@RequiredArgsConstructor
public class StudentLectureArchiveRestController {
	private final StudentLectureArchiveRestService studentLectureArchiveRestService;
	// 강좌 자료실 첨부파일 다운 횟수 증가
	@Operation(summary = "자료실 첨부파일 다운로드 횟수 증가")
	@ApiResponse(responseCode = "200", description = "증가한 뒤의 다운로드 횟수", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "첨부파일이 없거나 권한이 없음", content = @Content)
	@PostMapping("auth/student/lecture/archive/archiveFileCount/{uuid}")
	public int archiveFileCount(HttpSession session, @Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name="uuid") String uuid) {	
		return studentLectureArchiveRestService.updateLectureArchiveFileCount(uuid, (String)session.getAttribute("loginId"));
	}
}
