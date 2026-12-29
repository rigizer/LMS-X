package gd.fintech.lms;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.common.NoticeWriter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// 안내 문구를 보여주고 작성하던 화면으로 돌아감
@ControllerAdvice
public class NoticeExceptionHandler {
	
	@ExceptionHandler(NoticeException.class)
	public void handleNotice(NoticeException e, HttpServletRequest request, HttpServletResponse response) throws IOException {
		NoticeWriter.write(request, response, e);
	}
	
	// 저장, 삭제 주소를 직접 열었을 때
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public void handleMethod(HttpRequestMethodNotSupportedException e, HttpServletRequest request, HttpServletResponse response) throws IOException {
		NoticeWriter.write(request, response, new NoticeException(HttpStatus.METHOD_NOT_ALLOWED, "주소로 직접 실행할 수 없습니다. 화면의 버튼을 이용해 주세요."));
	}
}
