package gd.fintech.lms.common;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// 안내 문구 응답 (화면 요청은 안내 후 이전 화면으로 돌아가고, 비동기 요청은 문구만 전달)
public final class NoticeWriter {
	private NoticeWriter() {
	}
	
	public static void write(HttpServletRequest request, HttpServletResponse response, NoticeException e) throws IOException {
		boolean isAjax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
		String body = isAjax ? e.getMessage() : """
				<!DOCTYPE html>
				<html lang="ko"><head><meta charset="UTF-8"><title>LMS-X</title></head>
				<body><p>%1$s</p><script>alert('%1$s'); history.back();</script></body></html>
				""".formatted(e.getMessage());
		response.setStatus(e.getStatus().value());
		response.setContentType(isAjax ? "text/plain;charset=UTF-8" : "text/html;charset=UTF-8");
		response.setHeader("Cache-Control", "no-store");
		// 공통 스크립트가 안내 문구를 표시할 응답 구분
		response.setHeader("X-Notice", "true");
		response.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
	}
}
