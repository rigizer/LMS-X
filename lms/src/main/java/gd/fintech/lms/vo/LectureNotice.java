package gd.fintech.lms.vo;

import lombok.Data;

import gd.fintech.lms.common.HtmlSanitizer;

// 강좌 공지사항 Vo

@Data
public class LectureNotice {
	private int		lectureNoticeNo;			// 강좌 공지사항 고유번호
	private int		lectureNo;					// 강좌 고유번호
	private String	lectureNoticeTitle;			// 강좌 공지사항 제목
	private String	lectureNoticeContent;		// 강좌 공지사항 내용
	private String	lectureNoticeCreatedate;	// 강좌 공지사항 정보 생성 일시
	private String	lectureNoticeUpdatedate;	// 강좌 공지사항 정보 업데이트 일시
	private int		lectureNoticeCount;			// 강좌 공지사항 조회수
	
	// 에디터 본문은 허용한 태그와 서식만 보관
	public void setLectureNoticeContent(String lectureNoticeContent) {
		this.lectureNoticeContent = HtmlSanitizer.clean(lectureNoticeContent);
	}
}
