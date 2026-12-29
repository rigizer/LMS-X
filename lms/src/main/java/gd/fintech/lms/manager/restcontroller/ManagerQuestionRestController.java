package gd.fintech.lms.manager.restcontroller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.manager.service.ManagerQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "운영자 질문", description = "강좌의 질문 첨부파일")
@RestController
@RequiredArgsConstructor
public class ManagerQuestionRestController {
	private final ManagerQuestionService managerQuestionService;
	
	// 질문 첨부파일 다운로드 횟수 증가
	@Operation(summary = "질문 첨부파일 다운로드 횟수 증가")
	@ApiResponse(responseCode = "200", description = "증가한 뒤의 다운로드 횟수", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "해당 강좌의 질문 첨부파일이 아님", content = @Content)
	@PostMapping("/auth/manager/lecture/{lectureNo}/question/questionSubmitFileCount/{uuid}")
	public int questionFileCount(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name = "lectureNo") int lectureNo,	// 강좌 고유번호
			@Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "uuid") String uuid) {			// 첨부파일 UUID
		return managerQuestionService.updateQuestionFileCount(uuid, lectureNo);
	}
}
