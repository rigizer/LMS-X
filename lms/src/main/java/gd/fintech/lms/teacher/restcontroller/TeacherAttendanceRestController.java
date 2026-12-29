package gd.fintech.lms.teacher.restcontroller;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.swagger.ResponseSchema.ErrorItem;
import gd.fintech.lms.teacher.restservice.TeacherAttendanceRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "강사 출석", description = "담당 강좌의 학생 출석")
@RestController
public class TeacherAttendanceRestController {
	@Autowired TeacherAttendanceRestService teacherAttendanceRestService;
	
	// 학생 출석 상태 입력
	@Operation(summary = "출석 상태 입력", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"attendanceState"}), schemaProperties = {
			@SchemaProperty(name = "attendanceState", schema = @Schema(type = "string", description = "출석 상태", allowableValues = {"출석", "결석", "외출", "조퇴", "지각"}, example = "출석")),
			@SchemaProperty(name = "attendanceRemark", schema = @Schema(type = "string", description = "사유 (비우면 사유 없음)", example = "병원 진료"))})))
	@ApiResponse(responseCode = "200", description = "입력 완료 (본문 없음)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "날짜 또는 출석 상태가 올바르지 않음", content = {@Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "날짜가 올바르지 않습니다.")),
			@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorItem.class))})
	@ApiResponse(responseCode = "403", description = "해당 강좌를 수강하는 학생이 아님", content = @Content)
	@ApiResponse(responseCode = "409", description = "이미 입력한 날짜", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "이미 출석 상태를 입력한 날짜입니다. 화면을 새로고침해 주세요.")))
	@PostMapping("/auth/teacher/lecture/{lectureNo}/attendance/insertAttendance/{currentYear}/{currentMonth}/{currentDay}/{accountId}")
	public void insertAttendance(@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name = "lectureNo") int lectureNo, 						// 강좌 고유번호
			@Parameter(description = "년", example = "2026") @PathVariable(name = "currentYear") int currentYear, 										// 년
			@Parameter(description = "월", example = "12") @PathVariable(name = "currentMonth") int currentMonth, 										// 월
			@Parameter(description = "일", example = "29") @PathVariable(name = "currentDay") int currentDay, 											// 일
			@Parameter(description = "학생 아이디", example = "student01") @PathVariable(name = "accountId") String accountId, 										// 학생 계정
			@Parameter(hidden = true) @RequestParam(value = "attendanceState") String attendanceState, 							// 출석 상태
			@Parameter(hidden = true) @RequestParam(value = "attendanceRemark", defaultValue = "") String attendanceRemark) {		// 출석 사유
		String attendanceDay;
		try {
			attendanceDay = LocalDate.parse("%04d-%02d-%02d".formatted(currentYear, currentMonth, currentDay)).toString();
		} catch (DateTimeException e) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "날짜가 올바르지 않습니다.");
		}
		
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("lectureNo", lectureNo);					// 강좌 고유번호
		map.put("attendanceDay", attendanceDay);			// 년
		map.put("accountId", accountId);					// 학생 계정
		map.put("attendanceState", attendanceState);		// 출석 상태
		if (attendanceRemark.equals("")) {
			map.put("attendanceRemark", null);				// 출석 사유 (X)
		} else {
			map.put("attendanceRemark", attendanceRemark);	// 출석 사유 (O)
		}
		
		teacherAttendanceRestService.insertAttendance(map);
	}
	
	// 학생 출석 상태 변경
	@Operation(summary = "출석 상태 변경", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"attendanceState"}), schemaProperties = {
			@SchemaProperty(name = "attendanceState", schema = @Schema(type = "string", description = "출석 상태", allowableValues = {"출석", "결석", "외출", "조퇴", "지각"}, example = "출석")),
			@SchemaProperty(name = "attendanceRemark", schema = @Schema(type = "string", description = "사유 (비우면 사유 없음)", example = "병원 진료"))})))
	@ApiResponse(responseCode = "200", description = "변경 완료 (본문 없음)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "400", description = "날짜가 숫자가 아니거나 출석 상태가 올바르지 않음", content = {@Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "출석 상태가 올바르지 않습니다.")),
			@Content(mediaType = "application/json", schema = @Schema(implementation = ErrorItem.class))})
	@ApiResponse(responseCode = "404", description = "해당 날짜에 입력한 출석 상태가 없음", content = @Content)
	@PostMapping("/auth/teacher/lecture/{lectureNo}/attendance/updateAttendance/{currentYear}/{currentMonth}/{currentDay}/{accountId}")
	public void updateAttendance(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name = "lectureNo") int lectureNo, 											// 강좌 고유번호
			@Parameter(description = "년", example = "2026") @PathVariable(name = "currentYear") int currentYear, 										// 년
			@Parameter(description = "월", example = "12") @PathVariable(name = "currentMonth") int currentMonth, 										// 월
			@Parameter(description = "일", example = "29") @PathVariable(name = "currentDay") int currentDay, 											// 일
			@Parameter(description = "학생 아이디", example = "student01") @PathVariable(name = "accountId") String accountId, 										// 학생 계정
			@Parameter(hidden = true) @RequestParam(value = "attendanceState") String attendanceState, 							// 출석 상태
			@Parameter(hidden = true) @RequestParam(value = "attendanceRemark", defaultValue = "") String attendanceRemark) {		// 출석 사유
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("lectureNo", lectureNo);					// 강좌 고유번호
		map.put("currentYear", currentYear);				// 년
		map.put("currentMonth", currentMonth);				// 월
		map.put("currentDay", currentDay);					// 일
		map.put("accountId", accountId);					// 학생 계정
		map.put("attendanceState", attendanceState);		// 출석 상태
		if (attendanceRemark.equals("")) {
			map.put("attendanceRemark", null);				// 출석 사유 (X)
		} else {
			map.put("attendanceRemark", attendanceRemark);	// 출석 사유 (O)
		}
		
		teacherAttendanceRestService.updateAttendance(map);
	}
}
