package gd.fintech.lms.common;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordHasherTest {
	// MariaDB에서 SELECT PASSWORD('password')로 만든 값
	private static final String LEGACY = "*2470C0C06DEE42FD1618BB99005ADCA2EC9D1E19";
	
	private final PasswordHasher hasher = new PasswordHasher();
	
	@Test
	void 새_비밀번호는_BCrypt로_저장하고_확인() {
		String hash = hasher.encode("비밀번호1");
		assertThat(hash).startsWith("$2a$").hasSize(60);
		assertThat(hasher.matches("비밀번호1", hash)).isTrue();
		assertThat(hasher.matches("비밀번호2", hash)).isFalse();
		assertThat(hasher.needsUpgrade("비밀번호1", hash)).isFalse();
	}
	
	@Test
	void 기존_비밀번호는_확인한_뒤_전환_대상() {
		assertThat(hasher.matches("password", LEGACY)).isTrue();
		assertThat(hasher.matches("Password", LEGACY)).isFalse();
		assertThat(hasher.needsUpgrade("password", LEGACY)).isTrue();
	}
	
	@Test
	void 없는_계정과_빈_값은_거부() {
		assertThat(hasher.matches("password", null)).isFalse();
		assertThat(hasher.matches("lms", null)).isFalse();
		assertThat(hasher.matches("lms", "")).isFalse();
		assertThat(hasher.matches(null, LEGACY)).isFalse();
		// 저장된 값 자체로는 로그인할 수 없음
		assertThat(hasher.matches(LEGACY, LEGACY)).isFalse();
	}
	
	@Test
	void 처리할_수_없는_길이는_저장하지_않음() {
		assertThatThrownBy(() -> hasher.encode("")).isInstanceOf(ResponseStatusException.class);
		assertThatThrownBy(() -> hasher.encode("a".repeat(73))).isInstanceOf(ResponseStatusException.class);
	}
}
