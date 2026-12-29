package gd.fintech.lms.common;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongSupplier;

import org.springframework.stereotype.Component;

// 로그인 실패 횟수 제한
// - 계정 + 접속 IP, 접속 IP 두 기준으로 확인하며 처음 실패한 시점부터 제한 시간이 지나면 자동으로 풀림
// - 계정만으로는 막지 않음 (다른 사람이 일부러 실패해서 정상 사용자를 막는 것을 방지)
// - 메모리에 저장하므로 앱을 다시 시작하면 초기화되고, 서버가 여러 대면 서버마다 따로 계산됨
// - 프록시 뒤에서는 APP_FORWARD_HEADERS=native 설정이 있어야 사용자별 IP로 계산됨
@Component
public class LoginAttemptLimiter {
	private static final int MAX_ACCOUNT_FAILURES = 10;
	private static final int MAX_IP_FAILURES = 100;
	private static final long WINDOW = Duration.ofMinutes(10).toNanos();
	private static final int MAX_ENTRIES = 50_000;
	
	private record Failure(int count, long startedAt) {}
	
	private final LongSupplier clock;
	// 오래된 기록부터 지워 메모리 사용량을 제한
	private final Map<String, Failure> failures = new LinkedHashMap<>() {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, Failure> eldest) {
			return size() > MAX_ENTRIES;
		}
	};
	
	public LoginAttemptLimiter() {
		this(System::nanoTime);
	}
	
	LoginAttemptLimiter(LongSupplier clock) {
		this.clock = clock;
	}
	
	public synchronized boolean isBlocked(String accountId, String ip) {
		return count(accountKey(accountId, ip)) >= MAX_ACCOUNT_FAILURES || count(ipKey(ip)) >= MAX_IP_FAILURES;
	}
	
	public synchronized void fail(String accountId, String ip) {
		add(accountKey(accountId, ip));
		add(ipKey(ip));
	}
	
	public synchronized void success(String accountId, String ip) {
		failures.remove(accountKey(accountId, ip));
	}
	
	private void add(String key) {
		int count = count(key);
		failures.put(key, new Failure(count + 1, count == 0 ? clock.getAsLong() : failures.get(key).startedAt()));
	}
	
	// 제한 시간이 지난 기록은 지우고 0으로 계산
	private int count(String key) {
		Failure failure = failures.get(key);
		if (failure != null && clock.getAsLong() - failure.startedAt() >= WINDOW) {
			failures.remove(key);
			failure = null;
		}
		return failure == null ? 0 : failure.count();
	}
	
	// DB가 대소문자와 끝 공백을 구분하지 않으므로 같은 계정으로 계산
	private String accountKey(String accountId, String ip) {
		String id = String.valueOf(accountId).strip().toLowerCase(Locale.ROOT);
		return "account:" + (id.length() > 50 ? id.substring(0, 50) : id) + "|" + ip;
	}
	
	private String ipKey(String ip) {
		return "ip:" + ip;
	}
}
