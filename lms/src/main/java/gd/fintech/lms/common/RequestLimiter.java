package gd.fintech.lms.common;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.LongSupplier;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

// 기준별 요청 횟수 계산
// - 처음 요청한 시점부터 제한 시간이 지나면 자동으로 0이 됨
// - 메모리에 저장하므로 앱을 다시 시작하면 초기화되고, 서버가 여러 대면 서버마다 따로 계산됨
@Component
public class RequestLimiter {
	private static final int MAX_ENTRIES = 50_000;
	
	private record Usage(int count, long startedAt, long window) {}
	
	private final LongSupplier clock;
	// 오래된 기록부터 지워 메모리 사용량을 제한
	private final Map<String, Usage> entries = new LinkedHashMap<>() {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, Usage> eldest) {
			return size() > MAX_ENTRIES;
		}
	};
	
	public RequestLimiter() {
		this(System::nanoTime);
	}
	
	RequestLimiter(LongSupplier clock) {
		this.clock = clock;
	}
	
	public synchronized int count(String key) {
		Usage entry = entries.get(key);
		if (entry != null && clock.getAsLong() - entry.startedAt() >= entry.window()) {
			entries.remove(key);
			entry = null;
		}
		return entry == null ? 0 : entry.count();
	}
	
	public synchronized void add(String key, Duration window) {
		int count = count(key);
		entries.put(key, count == 0 ? new Usage(1, clock.getAsLong(), window.toNanos())
				: new Usage(count + 1, entries.get(key).startedAt(), entries.get(key).window()));
	}
	
	public synchronized void reset(String key) {
		entries.remove(key);
	}
	
	// 비밀번호 찾기의 회원 정보 확인
	public void checkForgot(String ip) {
		check("forgotCheck:" + ip, 20, Duration.ofMinutes(10));
	}
	
	// 비밀번호 찾기 요청
	public void checkForgotMail(String ip) {
		check("forgotMail:" + ip, 20, Duration.ofHours(1));
	}
	
	// 같은 계정의 임시 비밀번호 발급
	public void checkForgotAccount(String accountId) {
		check("forgotAccount:" + accountId, 5, Duration.ofHours(1));
	}
	
	// 아이디, 이메일 중복 확인 (강의실처럼 여러 명이 같은 IP를 쓰는 경우를 고려)
	public void checkDuplicate(String ip) {
		check("duplicate:" + ip, 100, Duration.ofMinutes(10));
	}
	
	// 회원가입
	public void checkSignup(String ip) {
		check("signup:" + ip, 50, Duration.ofMinutes(10));
	}
	
	// 횟수를 먼저 더하고, 제한을 넘으면 중단
	public synchronized void check(String key, int max, Duration window) {
		if (count(key) >= max) {
			throw new NoticeException(HttpStatus.TOO_MANY_REQUESTS, "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요.");
		}
		add(key, window);
	}
}
