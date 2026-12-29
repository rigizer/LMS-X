package gd.fintech.lms.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// 요청한 자원에 대한 권한 확인 (예외가 발생하면 트랜잭션도 취소됨)
public final class Access {
	
	private Access() {
	}
	
	// 권한이 없으면 403
	public static void check(boolean allowed) {
		if (!allowed) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		}
	}
	
	// 조회 결과가 없으면 404 (본인 또는 해당 강좌의 자원이 아닌 경우 포함)
	public static <T> T found(T value) {
		if (value == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
		return value;
	}
	
	// 수정, 삭제된 행이 없으면 404
	public static void changed(int rows) {
		if (rows == 0) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
	}
}
