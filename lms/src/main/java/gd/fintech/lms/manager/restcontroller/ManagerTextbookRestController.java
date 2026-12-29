package gd.fintech.lms.manager.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.manager.restservice.ManagerTextbookRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "운영자 교재", description = "교재 등록 확인")
@RestController
public class ManagerTextbookRestController {
	@Autowired private ManagerTextbookRestService managerTextbookRestService;
	
	@Operation(summary = "교재 ISBN 중복 확인")
	@ApiResponse(responseCode = "200", description = "이미 등록된 ISBN이면 문자열 false, 등록할 수 있으면 빈 본문", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "false")))
	@GetMapping("/auth/manager/textbook/textbookCheck/{textbookIsbn}")
	public String selectTextbookCheck(@Parameter(description = "확인할 ISBN", example = "9788968480011") @PathVariable(name="textbookIsbn")String textbookIsbn) {
		return managerTextbookRestService.selectManagerTextbookCheck(textbookIsbn);
	}
}
