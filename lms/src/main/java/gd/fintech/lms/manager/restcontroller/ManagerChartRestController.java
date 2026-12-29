package gd.fintech.lms.manager.restcontroller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.manager.restservice.ManagerChartRestService;
import gd.fintech.lms.swagger.ResponseSchema.AttendanceRateItem;
import gd.fintech.lms.swagger.ResponseSchema.AvgGradeItem;
import gd.fintech.lms.swagger.ResponseSchema.LectureStarItem;
import gd.fintech.lms.swagger.ResponseSchema.LoginLogItem;
import gd.fintech.lms.swagger.ResponseSchema.MinMaxGradeItem;
import gd.fintech.lms.swagger.ResponseSchema.MonthlyLoginItem;
import gd.fintech.lms.swagger.ResponseSchema.ReportAverageItem;
import gd.fintech.lms.swagger.ResponseSchema.StudentGradeItem;
import gd.fintech.lms.swagger.ResponseSchema.StudentPointItem;
import gd.fintech.lms.swagger.ResponseSchema.StudentStarItem;
import gd.fintech.lms.swagger.ResponseSchema.SubmissionRateItem;
import gd.fintech.lms.vo.Report;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "운영자 통계", description = "차트에 사용하는 통계 (데이터가 없으면 빈 목록)")
@RestController
public class ManagerChartRestController {
	@Autowired ManagerChartRestService managerChartRestService;
	
	// 해당 강좌의 과제 리스트 가져오기
	@Operation(summary = "강좌의 과제 목록")
	@ApiResponse(responseCode = "200", description = "최근에 만든 순서 (고유번호와 제목 외의 값은 null)", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Report.class))))
	@GetMapping("auth/manager/chart/reportListByLectureNo/{lectureNo}")
	public List<Report> reportListByLectureNo(@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo") int lectureNo){
		return managerChartRestService.selectReportListByLectureNo(lectureNo);
	}
	
	// 최근 2주일 접속 트래픽
	@Operation(summary = "최근 일별 접속 수")
	@ApiResponse(responseCode = "200", description = "최근 10일 전부터 오늘까지의 날짜 순서 (접속이 없는 날은 제외)", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LoginLogItem.class))))
	@GetMapping("auth/manager/chart/latestLoginLog")
	public List<Map<String, Object>> LatestLoginLog(){
		return managerChartRestService.selectLatestLoginLog();
	}
	
	// 강의별 성적 평균
	@Operation(summary = "강좌별 답안 점수 평균")
	@ApiResponse(responseCode = "200", description = "제출한 답안이 있는 강좌의 평균 점수", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = AvgGradeItem.class))))
	@GetMapping("auth/manager/chart/avgGradeByLecture")
	public List<Map<String, Object>> AvgGradeByLecture(){
		return managerChartRestService.selectAvgGradeByLecture();
	}
	
	// 강의별 최대/최소 성적
	@Operation(summary = "강좌별 최저, 최고 성적")
	@ApiResponse(responseCode = "200", description = "제출한 답안이 있는 강좌의 최저, 최고 성적", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = MinMaxGradeItem.class))))
	@GetMapping("auth/manager/chart/minMaxGradeByLecture")
	public List<Map<String, Object>> MinMaxGradeByLecture(){
		return managerChartRestService.selectMinMaxGradeByLecture();
	}
	
	// 학생별 성적
	@Operation(summary = "학생별 성적")
	@ApiResponse(responseCode = "200", description = "답안을 제출한 학생의 총점", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StudentGradeItem.class))))
	@GetMapping("auth/manager/chart/gradeBySubject/{lectureNo}")
	public List<Map<String, Object>> GradeBySubject(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo")int lectureNo){
		return managerChartRestService.selectGradeBySubject(lectureNo);
	}
	
	// 학생별 출석률
	@Operation(summary = "학생별 출석률")
	@ApiResponse(responseCode = "200", description = "출석 기록이 있는 학생의 출석률", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = AttendanceRateItem.class))))
	@GetMapping("auth/manager/chart/attendanceRateByStudent/{lectureNo}")
	public List<Map<String, Object>> AttendanceRateByStudent(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo")int lectureNo){
		return managerChartRestService.selectAttendanceRateByStudent(lectureNo);
	}
	
	// 강좌별 별점 점수
	@Operation(summary = "강좌별 평점")
	@ApiResponse(responseCode = "200", description = "수강신청이 있는 강좌의 평점 평균", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = LectureStarItem.class))))
	@GetMapping("auth/manager/chart/starRatingByLecture")
	public List<Map<String, Object>> StarRatingByLecture(){
		return managerChartRestService.selectStarRatingByLecture();
	}
	
	// 학생별 과제 점수
	@Operation(summary = "학생별 과제 점수")
	@ApiResponse(responseCode = "200", description = "수강 중이거나 수료한 학생의 과제 점수", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StudentPointItem.class))))
	@ApiResponse(responseCode = "400", description = "과제 고유번호가 숫자가 아님", content = @Content)
	@GetMapping("auth/manager/chart/attendanceCountByLecture/{lectureNo}/{reportNo}")
	public List<Map<String, Object>> AttendanceCountByLecture(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo")int lectureNo,
			@Parameter(description = "과제 고유번호", example = "1") @PathVariable(name="reportNo")int reportNo){
		return managerChartRestService.selectReportCountByStudent(reportNo, lectureNo);
	}
	
	// 강좌별 과제 제출률
	@Operation(summary = "과제별 제출률")
	@ApiResponse(responseCode = "200", description = "강좌의 과제별 제출률", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = SubmissionRateItem.class))))
	@GetMapping("auth/manager/chart/reportSubmissionRateByLecture/{lectureNo}")
	public List<Map<String, Object>> ReportSubmissionRateByLecture(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo")int lectureNo){
		return managerChartRestService.selectReportSubmissionRateByLecture(lectureNo);
	}
	
	// 월별 로그인 횟수
	@Operation(summary = "월별 로그인 횟수", description = "현재는 조회 조건의 이름이 맞지 않아 로그인 기록이 있어도 항상 빈 목록으로 응답합니다.")
	@ApiResponse(responseCode = "200", description = "계정별 로그인 횟수", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = MonthlyLoginItem.class))))
	@ApiResponse(responseCode = "400", description = "년 또는 월이 숫자가 아님", content = @Content)
	@GetMapping("auth/manager/chart/loginCountByMonth/{year}/{month}")
	public List<Map<String, Object>> LoginCountByMonth(
			@Parameter(description = "년", example = "2026") @PathVariable(name="year")int year,
			@Parameter(description = "월", example = "12") @PathVariable(name="month")int month){
		return managerChartRestService.selectLoginCountByMonth(year, month);
	}
	
	// 강의별 과제 점수 평균
	@Operation(summary = "과제별 점수 평균")
	@ApiResponse(responseCode = "200", description = "강좌의 과제별 점수 평균", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ReportAverageItem.class))))
	@GetMapping("auth/manager/chart/avgReportByLecture/{lectureNo}")
	public List<Map<String, Object>> AvgReportByLecture(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo")int lectureNo){
		return managerChartRestService.selectAvgReportByLecture(lectureNo);
	}
	
	// 학생별 과제 점수 평균
	@Operation(summary = "학생별 과제 점수 평균")
	@ApiResponse(responseCode = "200", description = "학생이 제출한 모든 과제의 점수 평균 (소수점 한 자리)", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StudentPointItem.class))))
	@GetMapping("auth/manager/chart/avgReportByStudent/{lectureNo}")
	public List<Map<String, Object>> AvgReportByStudent(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo")int lectureNo){
		return managerChartRestService.selectAvgReportByStudent(lectureNo);
	}
	
	// 학생별 별점 점수
	@Operation(summary = "학생별 평점")
	@ApiResponse(responseCode = "200", description = "학생이 강좌에 준 평점", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StudentStarItem.class))))
	@GetMapping("auth/manager/chart/studentStarRatingScore/{lectureNo}")
	public List<Map<String, Object>> studentStarRatingScore(
			@Parameter(description = "강좌 고유번호", example = "1") @PathVariable(name="lectureNo")int lectureNo){
		return managerChartRestService.selectStudentStarRatingScore(lectureNo);
	}
}
