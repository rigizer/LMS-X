package gd.fintech.lms.common;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;

// 회원 정보 입력 규칙 (가입과 수정할 때만 확인하므로 기존 계정의 로그인에는 영향 없음)
public final class MemberRules {
	// 회원가입 화면의 아이디 규칙과 같음
	private static final Pattern ACCOUNT_ID = Pattern.compile("[a-zA-Z0-9]{4,12}");
	// 글자나 숫자로 시작, 이름이 주소와 채팅 메세지에 들어가므로 / , 등은 제외
	private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N} .·'()-]{0,49}");
	
	// 회원가입, 비밀번호 수정 화면의 비밀번호 규칙과 같음
	private static final Pattern PASSWORD = Pattern.compile("(?=.*[0-9])(?=.*[a-zA-Z])[0-9a-zA-Z]{8,18}");
	
	private MemberRules() {
	}
	
	public static void checkAccountId(String accountId) {
		if (accountId == null || !ACCOUNT_ID.matcher(accountId).matches()) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "아이디는 영문과 숫자 4~12자로 입력해 주세요.");
		}
	}
	
	public static void checkPassword(String password) {
		if (password == null || !PASSWORD.matcher(password).matches()) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "비밀번호는 영문과 숫자를 포함해 8~18자로 입력해 주세요.");
		}
	}
	
	public static void checkName(String name) {
		if (name == null || !NAME.matcher(name.strip()).matches() || name.contains("..")) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "이름에 사용할 수 없는 문자가 있습니다.");
		}
	}
}
