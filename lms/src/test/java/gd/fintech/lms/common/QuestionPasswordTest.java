package gd.fintech.lms.common;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class QuestionPasswordTest {
	private final QuestionPassword questionPassword = new QuestionPassword(new PasswordHasher());
	
	@Test
	void 암호화하여_저장하고_확인() {
		String saved = questionPassword.encode("demo");
		assertThat(questionPassword.isEncoded(saved)).isTrue();
		assertThat(questionPassword.matches("demo", saved)).isTrue();
		assertThat(questionPassword.matches("Demo", saved)).isFalse();
		assertThat(questionPassword.matches(saved, saved)).isFalse();
		assertThat(questionPassword.matches(null, saved)).isFalse();
	}
	
	@Test
	void 전환되지_않은_기존_비밀번호_확인() {
		assertThat(questionPassword.isEncoded("demo")).isFalse();
		assertThat(questionPassword.matches("demo", "demo")).isTrue();
		assertThat(questionPassword.matches("0", "demo")).isFalse();
	}
	
	@Test
	void 빈_비밀번호는_비밀글이_아님() {
		assertThat(questionPassword.encode("")).isEmpty();
		assertThat(questionPassword.encode(null)).isEmpty();
	}
	
	@Test
	void 긴_비밀번호는_끝까지_구분() {
		String password = "가".repeat(50);
		assertThat(questionPassword.matches(password, questionPassword.encode(password))).isTrue();
		assertThat(questionPassword.matches(password + "나", questionPassword.encode(password))).isFalse();
	}
}
