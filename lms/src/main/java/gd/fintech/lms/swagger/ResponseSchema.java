package gd.fintech.lms.swagger;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

// Map으로 응답하는 API의 문서용 형식 (실제 응답에는 사용하지 않음)
// 이름은 각 Mapper.xml의 조회 결과 이름과 같아야 함
public final class ResponseSchema {
	private ResponseSchema() {
	}
	
	@Schema(name = "AccountItem", description = "계정 검색 결과")
	public record AccountItem(
			@Schema(description = "계정 아이디", example = "student01") String accountId,
			@Schema(description = "이름", example = "김태겸") String accountName) {
	}
	
	@Schema(name = "CsrfTokenItem", description = "현재 세션의 요청 토큰")
	public record CsrfTokenItem(
			@Schema(description = "X-CSRF-Token 헤더에 넣을 값 (세션마다 다름)", example = "세션별 토큰") String token,
			@Schema(description = "로그인한 계정 아이디 (로그인하지 않았으면 빈 문자열)", example = "admin") String loginId) {
	}
	
	@Schema(name = "ErrorItem", description = "오류 응답")
	public record ErrorItem(
			@Schema(description = "발생 시각", example = "2026-12-29T05:00:00.000+00:00") String timestamp,
			@Schema(description = "상태 코드", example = "404") int status,
			@Schema(description = "상태 이름", example = "Not Found") String error,
			@Schema(description = "요청 주소", example = "/lms/auth/...") String path) {
	}
	
	@Schema(name = "LoginLogItem", description = "일별 접속 수")
	public record LoginLogItem(
			@Schema(description = "날짜", example = "2026-12-29") String day,
			@Schema(description = "로그인 횟수", example = "12") long cnt) {
	}
	
	@Schema(name = "AvgGradeItem", description = "강좌별 최종평가 평균 성적")
	public record AvgGradeItem(
			@JsonProperty("lecture_no") @Schema(description = "강좌 고유번호", example = "1") int lectureNo,
			@JsonProperty("lecture_name") @Schema(description = "강좌 이름", example = "자바 기초") String lectureName,
			@Schema(description = "답안을 제출한 학생의 총점 평균", example = "75.0000") double avg) {
	}
	
	@Schema(name = "MinMaxGradeItem", description = "강좌별 최저, 최고 성적")
	public record MinMaxGradeItem(
			@JsonProperty("lecture_no") @Schema(description = "강좌 고유번호", example = "1") int lectureNo,
			@JsonProperty("lecture_name") @Schema(description = "강좌 이름", example = "자바 기초") String lectureName,
			@JsonProperty("min_score") @Schema(description = "학생별 총점 중 최저 점수", example = "40") int minScore,
			@JsonProperty("max_score") @Schema(description = "학생별 총점 중 최고 점수", example = "100") int maxScore) {
	}
	
	@Schema(name = "StudentGradeItem", description = "학생별 성적")
	public record StudentGradeItem(
			@JsonProperty("lecture_no") @Schema(description = "강좌 고유번호", example = "1") int lectureNo,
			@JsonProperty("lecture_name") @Schema(description = "강좌 이름", example = "자바 기초") String lectureName,
			@JsonProperty("account_id") @Schema(description = "학생 아이디", example = "student01") String accountId,
			@JsonProperty("sum_score") @Schema(description = "총점", example = "80") int sumScore) {
	}
	
	@Schema(name = "AttendanceRateItem", description = "학생별 출석률")
	public record AttendanceRateItem(
			@JsonProperty("lecture_no") @Schema(description = "강좌 고유번호", example = "1") int lectureNo,
			@JsonProperty("account_id") @Schema(description = "학생 아이디", example = "student01") String accountId,
			@Schema(description = "과목 총 이수일 대비 출석률 (%)", example = "85.00") double att) {
	}
	
	@Schema(name = "LectureStarItem", description = "강좌별 평점")
	public record LectureStarItem(
			@JsonProperty("lecture_name") @Schema(description = "강좌 이름", example = "자바 기초") String lectureName,
			@Schema(description = "평점 평균 (0~5)", example = "4.5") double point) {
	}
	
	@Schema(name = "StudentPointItem", description = "학생별 과제 점수")
	public record StudentPointItem(
			@JsonProperty("account_id") @Schema(description = "학생 아이디", example = "student01") String accountId,
			@Schema(description = "과제 점수 (제출하지 않았거나 채점 전이면 0)", example = "90") double point) {
	}
	
	@Schema(name = "SubmissionRateItem", description = "과제별 제출률")
	public record SubmissionRateItem(
			@Schema(description = "강좌 고유번호", example = "1") int lectureNo,
			@Schema(description = "강좌 이름", example = "자바 기초") String lectureName,
			@Schema(description = "과제 고유번호", example = "1") int reportNo,
			@Schema(description = "과제 제목", example = "1주차 과제") String reportTitle,
			@Schema(description = "제출한 학생 수", example = "3") long studentSubmitted,
			@Schema(description = "전체 학생 수", example = "4") long totalStudent,
			@Schema(description = "제출률 (%)", example = "75") int submissionRate) {
	}
	
	@Schema(name = "ReportAverageItem", description = "과제별 점수 평균")
	public record ReportAverageItem(
			@Schema(description = "강좌 고유번호", example = "1") int lectureNo,
			@Schema(description = "강좌 이름", example = "자바 기초") String lectureName,
			@Schema(description = "과제 고유번호", example = "1") int reportNo,
			@Schema(description = "과제 제목", example = "1주차 과제") String reportTitle,
			@Schema(description = "제출한 학생 수", example = "3") long studentSubmitted,
			@Schema(description = "전체 학생 수", example = "4") long totalStudent,
			@JsonProperty("Averagescore") @Schema(description = "전체 학생 기준 평균 점수 (제출한 학생이 없으면 항목이 없음)", example = "67.5000", requiredMode = Schema.RequiredMode.NOT_REQUIRED) Double averageScore) {
	}
	
	@Schema(name = "StudentStarItem", description = "학생이 준 평점")
	public record StudentStarItem(
			@JsonProperty("lecture_no") @Schema(description = "강좌 고유번호", example = "1") int lectureNo,
			@JsonProperty("account_id") @Schema(description = "학생 아이디", example = "student01") String accountId,
			@JsonProperty("class_registration_point") @Schema(description = "평점 (0은 평가하지 않음)", example = "5", allowableValues = {"0", "1", "2", "3", "4", "5"}) String point) {
	}
	
	@Schema(name = "MonthlyLoginItem", description = "월별 로그인 횟수")
	public record MonthlyLoginItem(
			@JsonProperty("account_id") @Schema(description = "계정 아이디", example = "student01") String accountId,
			@JsonProperty("YEAR(login_log_date)") @Schema(description = "년", example = "2026") int year,
			@JsonProperty("MONTH(login_log_date)") @Schema(description = "월", example = "12") int month,
			@JsonProperty("COUNT(*)") @Schema(description = "로그인 횟수", example = "7") long count) {
	}
}
