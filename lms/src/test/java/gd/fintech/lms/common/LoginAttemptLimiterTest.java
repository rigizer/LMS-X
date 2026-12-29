package gd.fintech.lms.common;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptLimiterTest {
	private final AtomicLong now = new AtomicLong();
	private final LoginAttemptLimiter limiter = new LoginAttemptLimiter(now::get);
	
	private void fail(String accountId, String ip, int times) {
		for (int i = 0; i < times; i++) {
			limiter.fail(accountId, ip);
		}
	}
	
	@Test
	void 같은_계정과_IP에서_10번_실패하면_제한() {
		fail("student01", "192.0.2.1", 9);
		assertThat(limiter.isBlocked("student01", "192.0.2.1")).isFalse();
		fail("student01", "192.0.2.1", 1);
		assertThat(limiter.isBlocked("student01", "192.0.2.1")).isTrue();
		assertThat(limiter.isBlocked("STUDENT01 ", "192.0.2.1")).isTrue();
		// 다른 곳에서 접속한 본인과 같은 IP의 다른 계정은 제한하지 않음
		assertThat(limiter.isBlocked("student01", "192.0.2.2")).isFalse();
		assertThat(limiter.isBlocked("student02", "192.0.2.1")).isFalse();
	}
	
	@Test
	void 제한_시간이_지나면_자동으로_풀림() {
		fail("student01", "192.0.2.1", 10);
		now.addAndGet(Duration.ofMinutes(10).toNanos() - 1);
		assertThat(limiter.isBlocked("student01", "192.0.2.1")).isTrue();
		now.addAndGet(1);
		assertThat(limiter.isBlocked("student01", "192.0.2.1")).isFalse();
	}
	
	@Test
	void 여러_계정을_시도하는_IP도_제한() {
		for (int i = 0; i < 100; i++) {
			limiter.fail("user" + i, "192.0.2.1");
		}
		assertThat(limiter.isBlocked("student01", "192.0.2.1")).isTrue();
		assertThat(limiter.isBlocked("student01", "192.0.2.2")).isFalse();
	}
	
	@Test
	void 로그인에_성공하면_계정_실패_횟수_초기화() {
		fail("student01", "192.0.2.1", 9);
		limiter.success("student01", "192.0.2.1");
		fail("student01", "192.0.2.1", 9);
		assertThat(limiter.isBlocked("student01", "192.0.2.1")).isFalse();
	}
}
