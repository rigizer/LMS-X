package gd.fintech.lms.common;

import org.springframework.http.HttpStatus;

import lombok.Getter;

// 요청을 처리할 수 없는 이유를 사용자에게 안내할 때 사용 (예외가 발생하면 트랜잭션도 취소됨)
@Getter
public class NoticeException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	
	private final HttpStatus status;
	
	// message는 화면에 그대로 표시되므로 요청 값을 넣지 않음
	public NoticeException(HttpStatus status, String message) {
		super(message);
		this.status = status;
	}
}
