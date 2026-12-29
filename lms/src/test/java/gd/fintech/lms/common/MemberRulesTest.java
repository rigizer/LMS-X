package gd.fintech.lms.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberRulesTest {
	
	@ParameterizedTest
	@ValueSource(strings = { "abcd", "student01", "ABCdef123456" })
	void 아이디_허용(String accountId) {
		assertThatCode(() -> MemberRules.checkAccountId(accountId)).doesNotThrowAnyException();
	}
	
	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "abc", "abcdefghijklm", "ab cd", "abcd\n", "ab/cd", "ab'cd", "<b>ab", "한글아이디" })
	void 아이디_거부(String accountId) {
		assertThatThrownBy(() -> MemberRules.checkAccountId(accountId)).isInstanceOf(NoticeException.class);
	}
	
	@ParameterizedTest
	@ValueSource(strings = { "김태겸", "John Smith Jr.", "O'Neil", "마리-클레르", "김태겸(A)" })
	void 이름_허용(String name) {
		assertThatCode(() -> MemberRules.checkName(name)).doesNotThrowAnyException();
	}
	
	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { " ", "..", "a..b", "a/b", "a\\b", "a,b", "a?b", "a#b", "<b>", "a\"b", "a;b", "a%2fb" })
	void 이름_거부(String name) {
		assertThatThrownBy(() -> MemberRules.checkName(name)).isInstanceOf(NoticeException.class);
	}
	
	@ParameterizedTest
	@ValueSource(strings = { "abcd1234", "1234567a", "Abcdefgh1234567890" })
	void 비밀번호_허용(String password) {
		assertThatCode(() -> MemberRules.checkPassword(password)).doesNotThrowAnyException();
	}
	
	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = { "abc1234", "abcdefgh", "12345678", "Abcdefgh12345678901", "abcd1234!", "abcd 1234", "abcd1234\n" })
	void 비밀번호_거부(String password) {
		assertThatThrownBy(() -> MemberRules.checkPassword(password)).isInstanceOf(NoticeException.class);
	}
	
	@Test
	void 긴_이름은_거부() {
		assertThatThrownBy(() -> MemberRules.checkName("가".repeat(51))).isInstanceOf(NoticeException.class);
	}
	
	// 화면의 안내 문구와 검사가 서버 규칙(8~18자)과 어긋나지 않는지 확인
	@ParameterizedTest
	@ValueSource(strings = { "studentSignup", "teacherSignup", "managerSignup", "auth/student/mypage/mypageOne", "auth/teacher/mypage/mypageOne", "auth/manager/mypage/mypageOne" })
	void 비밀번호_화면_안내(String view) throws IOException {
		String jsp = Files.readString(Path.of("src/main/webapp/WEB-INF/view", view + ".jsp"));
		assertThat(Pattern.compile("\\d+~\\d+자").matcher(jsp).results().map(r -> r.group())).isNotEmpty().containsOnly("8~18자");
		assertThat(jsp).contains("[0-9a-zA-Z]{8,18}$/");
	}
}
