package gd.fintech.lms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

// 첨부파일 내려받기 권한 확인에 필요한 정보
@Data
public class DownloadFile {
	private String	original;		// 원본 파일명
	private int		lectureNo;		// 강좌 고유번호
	private String	ownerId;		// 질문 작성자, 과제 제출자 (자료와 강의계획서는 없음)
	private int		questionNo;		// 질문 고유번호 (질문 첨부파일만)
	@ToString.Exclude
	@Schema(hidden = true)
	private String	questionPassword;	// 비밀글 비밀번호 (질문 첨부파일만)
}
