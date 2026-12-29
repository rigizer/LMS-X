package gd.fintech.lms.student.restcontroller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.student.restservice.StudentReportRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Tag(name = "학생 과제", description = "본인이 제출한 과제의 첨부파일과 제출 기간")
@RestController
@RequiredArgsConstructor
public class StudentReportRestController {
	private final StudentReportRestService studentReportRestService;
	
	// 과제 제출 첨부파일 다운로드 횟수 증가
	@Operation(summary = "제출한 과제의 첨부파일 다운로드 횟수 증가")
	@ApiResponse(responseCode = "200", description = "증가한 뒤의 다운로드 횟수", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "첨부파일이 없거나 권한이 없음", content = @Content)
	@PostMapping("auth/student/lecture/report/reportSubmitFileCount/{uuid}")
	public int reportSubmitFileCount(HttpSession session, @Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "uuid") String uuid) {
		return studentReportRestService.updateReportSubmitFileCount(uuid, (String)session.getAttribute("loginId"));
	}
	
	// 과제 제출 첨부파일 한개 삭제
	@Operation(summary = "제출한 과제의 첨부파일 삭제", description = "저장된 파일도 함께 삭제되며 되돌릴 수 없습니다.")
	@ApiResponse(responseCode = "200", description = "삭제 완료 (본문 없음)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "첨부파일이 없거나, 본인의 과제가 아니거나, 제출 기간이 아님", content = @Content)
	@PostMapping("auth/student/lecture/report/deleteReportSubmitFileOne/{uuid}")
	public void deleteReportSubmitFileOne(HttpSession session,
			@Parameter(description = "첨부파일의 저장 파일명 (UUID와 확장자)", example = "0f8fad5bd9cb469fa16570867728950e.pdf") @PathVariable(name = "uuid") String uuid) {
		studentReportRestService.deleteReportSubmitFileOne(uuid, (String)session.getAttribute("loginId"));
	}
	
	// 해당 과제가 제출 기간 인지
	@Operation(summary = "과제 제출 기간 확인")
	@ApiResponse(responseCode = "200", description = "제출 기간이면 true, 아니거나 없는 과제이면 false", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "과제 고유번호가 숫자가 아님", content = @Content)
	@PostMapping("auth/student/lecture/report/checkReportSubmitDate/{reportNo}")
	public boolean checkReportSubmitDate(@Parameter(description = "과제 고유번호", example = "1") @PathVariable(name = "reportNo") int reportNo) {
		// 제출기간이 맞다면 true
		if(studentReportRestService.selectCheckReportSubmitDate(reportNo) > 0) {
			return true;
		}
		// 아니면 false
		return false;
	}
}
