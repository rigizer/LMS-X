package gd.fintech.lms.manager.restcontroller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.manager.restservice.ManagerLectureArchiveRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "운영자 자료실", description = "강좌의 자료실 첨부파일")
@RestController
@RequiredArgsConstructor
public class ManagerLectureArchiveRestController {
	private final ManagerLectureArchiveRestService managerLectureArchiveRestService;
	
	// 강좌 자료실 첨부파일 다운로드 횟수 증가
	@Operation(summary = "자료실 첨부파일 다운로드 횟수 증가", description = "첨부파일이 강좌의 자료인지는 확인하지 않습니다.")
	@ApiResponse(responseCode = "200", description = "증가한 뒤의 다운로드 횟수", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "첨부파일이 없음", content = @Content)
	@PostMapping("/auth/manager/lecture/{lectureNo}/archive/archiveFileCount/{lectureArchiveFileUuid}")
	public int archiveFileCount(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name = "lectureNo") int lectureNo, 	// 강좌 고유번호
			@Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "lectureArchiveFileUuid") String lectureArchiveFileUuid) {			// 첨부파일 UUID
		return managerLectureArchiveRestService.updateLectureArchiveFileCount(lectureArchiveFileUuid);
	}
}
