package gd.fintech.lms.student.restcontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.student.restservice.StudentLectureRestService;
import gd.fintech.lms.vo.ClassRegistration;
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

@Tag(name = "학생 수강신청", description = "수강신청 확인")
@RestController
public class StudentLectureRestController {
	@Autowired StudentLectureRestService studentLectureRestService;
	
	// 해당 강좌가 이미 수강신청이 되어있는지 체크
	@Operation(summary = "수강신청 가능 여부 확인", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"lectureNo"}), schemaProperties = {
			@SchemaProperty(name = "lectureNo", schema = @Schema(type = "integer", description = "강좌 고유번호", example = "1"))})))
	@ApiResponse(responseCode = "200", description = "신청 내역이 없으면 true, 이미 신청한 강좌이면 false (취소, 과락 포함)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "강좌 고유번호가 숫자가 아님", content = @Content)
	@PostMapping("auth/student/lecture/checkClassRegistration")
	public boolean checkClassRegistration(@Parameter(hidden = true) ClassRegistration classRegistration, ServletRequest request) {
		// 세션에서 로그인 아이디 가져옴
		HttpSession session = ((HttpServletRequest)request).getSession();
		String studentId = (String)session.getAttribute("loginId");
		
		// classRegistration에 데이터 추가
		classRegistration.setAccountId(studentId);

		return studentLectureRestService.selectCheckClassRegistration(classRegistration);
	}
	
}
