package gd.fintech.lms.common;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RequestLimiterTest {
	private final AtomicLong now = new AtomicLong();
	private final RequestLimiter limiter = new RequestLimiter(now::get);
	private final Duration window = Duration.ofMinutes(10);
	
	@Test
	void 횟수를_넘으면_제한하고_시간이_지나면_풀림() {
		for (int i = 0; i < 3; i++) {
			limiter.check("a", 3, window);
		}
		assertThatThrownBy(() -> limiter.check("a", 3, window)).isInstanceOf(NoticeException.class);
		assertThatCode(() -> limiter.check("b", 3, window)).doesNotThrowAnyException();
		now.addAndGet(window.toNanos());
		assertThatCode(() -> limiter.check("a", 3, window)).doesNotThrowAnyException();
	}
	
	@Test
	void 초기화하면_처음부터_계산() {
		limiter.check("a", 1, window);
		limiter.reset("a");
		assertThatCode(() -> limiter.check("a", 1, window)).doesNotThrowAnyException();
	}
}
