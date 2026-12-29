package gd.fintech.lms;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;

// 계정별 로그인 세션 보관 (비밀번호를 변경하면 다른 세션을 로그아웃 처리)
// 메모리에 저장하므로 서버가 여러 대면 같은 서버의 세션만 처리됨
@Component
public class LoginSessions implements HttpSessionAttributeListener {
	private static final String LOGIN_ID = "loginId";
	
	private final Map<String, Set<HttpSession>> sessions = new ConcurrentHashMap<>();
	
	@Override
	public void attributeAdded(HttpSessionBindingEvent se) {
		if (LOGIN_ID.equals(se.getName())) {
			add((String)se.getValue(), se.getSession());
		}
	}
	
	@Override
	public void attributeRemoved(HttpSessionBindingEvent se) {
		if (LOGIN_ID.equals(se.getName())) {
			remove((String)se.getValue(), se.getSession());
		}
	}
	
	// getValue()는 바뀌기 전의 값
	@Override
	public void attributeReplaced(HttpSessionBindingEvent se) {
		if (LOGIN_ID.equals(se.getName())) {
			remove((String)se.getValue(), se.getSession());
			add((String)se.getSession().getAttribute(LOGIN_ID), se.getSession());
		}
	}
	
	// current를 제외한 세션 종료 (current가 null이면 모두 종료)
	public void closeOthers(String accountId, HttpSession current) {
		for (HttpSession session : Set.copyOf(sessions.getOrDefault(accountId, Set.of()))) {
			try {
				if (current == null || !session.getId().equals(current.getId())) {
					session.invalidate();
				}
			} catch (IllegalStateException e) {
				// 이미 종료된 세션
			}
		}
	}
	
	private void add(String accountId, HttpSession session) {
		sessions.compute(accountId, (id, saved) -> {
			Set<HttpSession> set = saved == null ? ConcurrentHashMap.newKeySet() : saved;
			set.add(session);
			return set;
		});
	}
	
	private void remove(String accountId, HttpSession session) {
		sessions.computeIfPresent(accountId, (id, saved) -> {
			saved.remove(session);
			return saved.isEmpty() ? null : saved;
		});
	}
}
