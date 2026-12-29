package gd.fintech.lms.student.restcontroller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.student.restservice.StudentNoteRestService;
import gd.fintech.lms.swagger.ResponseSchema.AccountItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "학생 쪽지", description = "쪽지를 보낼 계정 검색")
@RestController
@RequiredArgsConstructor
public class StudentNoteRestController {
	private final StudentNoteRestService studentNoteRestService;
	
	// 검색으로 계정 목록 가져오기
	@Operation(summary = "받는 사람 검색")
	@ApiResponse(responseCode = "200", description = "아이디 또는 이름에 검색어가 포함된 계정 (관리자 제외, 결과가 없으면 빈 목록)", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = AccountItem.class))))
	@GetMapping("auth/student/note/accountList/{searchAccount}")
	public List<Map<String, Object>> accountList(@Parameter(description = "검색할 아이디 또는 이름의 일부", example = "01") @PathVariable(name="searchAccount") String searchAccount){
		return studentNoteRestService.selectAccountList(searchAccount);
	}
}
