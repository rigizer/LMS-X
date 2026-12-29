package gd.fintech.lms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import gd.fintech.lms.common.HtmlSanitizer;

// 과제 Vo
// 강사가 출제한 과제를 기록한다.

@Data
public class Report {
	@Schema(description = "과제 고유번호", example = "1")
	private int		reportNo;			// 과제 고유번호
	@Schema(description = "강좌 고유번호", example = "1")
	private int		lectureNo;			// 강좌 고유번호
	@Schema(description = "과제 제목", example = "1주차 과제")
	private String	reportTitle;		// 과제 제목
	@Schema(description = "과제 내용 (HTML)", nullable = true)
	private String	reportContent;		// 과제 내용
	@Schema(description = "과제 생성 일시", nullable = true)
	private String	reportCreatedate;	// 과제 생성 일시 (과제 출제 일시)
	@Schema(description = "과제 업데이트 일시", nullable = true)
	private String	reportUpdatedate;	// 과제 업데이트 일시
	@Schema(description = "과제 시작일", nullable = true)
	private String	reportStartdate;	// 과제 시작일
	@Schema(description = "과제 마감일", nullable = true)
	private String	reportEnddate;		// 과제 마감일
	
	// 에디터 본문은 허용한 태그와 서식만 보관
	public void setReportContent(String reportContent) {
		this.reportContent = HtmlSanitizer.clean(reportContent);
	}
}
