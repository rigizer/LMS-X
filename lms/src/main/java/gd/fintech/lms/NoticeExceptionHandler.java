package gd.fintech.lms;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import gd.fintech.lms.common.NoticeException;

// 안내 문구를 보여주고 작성하던 화면으로 돌아감
@ControllerAdvice
public class NoticeExceptionHandler {
	
	@ExceptionHandler(NoticeException.class)
	public ResponseEntity<String> handleNotice(NoticeException e) {
		String html = """
				<!DOCTYPE html>
				<html lang="ko"><head><meta charset="UTF-8"><title>LMS-X</title></head>
				<body><p>%1$s</p><script>alert('%1$s'); history.back();</script></body></html>
				""".formatted(e.getMessage());
		return ResponseEntity.status(e.getStatus())
				.contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
				.body(html);
	}
}
