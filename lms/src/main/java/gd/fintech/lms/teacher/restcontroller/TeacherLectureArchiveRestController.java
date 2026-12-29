package gd.fintech.lms.teacher.restcontroller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.teacher.restservice.TeacherLectureArchiveRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "강사 자료실", description = "담당 강좌의 자료실 첨부파일")
@RestController
@RequiredArgsConstructor
public class TeacherLectureArchiveRestController {
	private final TeacherLectureArchiveRestService teacherLectureArchiveRestService;
	
	// 강좌 자료실 첨부파일 다운로드 횟수 증가
	@Operation(summary = "자료실 첨부파일 다운로드 횟수 증가")
	@ApiResponse(responseCode = "200", description = "증가한 뒤의 다운로드 횟수", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "첨부파일이 없거나 권한이 없음", content = @Content)
	@PostMapping("/auth/teacher/lecture/{lectureNo}/archive/archiveSubmitFileCount/{uuid}")
	public int archiveFileCount(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name = "lectureNo") int lectureNo, 	// 강좌 고유번호
			@Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "uuid") String uuid) {			// 첨부파일 UUID
		return teacherLectureArchiveRestService.updateLectureArchiveFileCount(uuid, lectureNo);
	}
	
	// 강좌 자료실 첨부파일 단일 삭제
	@Operation(summary = "자료실 첨부파일 삭제", description = "저장된 파일도 함께 삭제되며 되돌릴 수 없습니다.")
	@ApiResponse(responseCode = "200", description = "삭제 완료 (본문 없음)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "해당 강좌의 첨부파일이 아님", content = @Content)
	@PostMapping("/auth/teacher/lecture/{lectureNo}/archive/deleteArchiveFileOne/{uuid}")
	public void deleteArchiveFileOne(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name = "lectureNo") int lectureNo, 	// 강좌 고유번호
			@Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "uuid") String uuid) {			// 첨부파일 UUID
		teacherLectureArchiveRestService.deleteArchiveFileOne(uuid, lectureNo);
	}
}
