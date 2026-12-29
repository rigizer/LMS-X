package gd.fintech.lms;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.service.ConnectorService;
import gd.fintech.lms.vo.Account;

// 접속자 현황 관리 (로그인, 로그아웃 감지)
@Component
@RequiredArgsConstructor
public class UserListener implements HttpSessionAttributeListener {
	private static final String LOGIN_ID = "loginId";
	
	private final ConnectorService connectorService;

	// 접속자 정보 (화면에서 connector 이름으로 사용)
	private final Map<String, Account> connector = new ConcurrentHashMap<>();
	// 계정별 로그인 세션 개수
	private final Map<String, Integer> sessionCount = new HashMap<>();
	
	// 세션에 값이 추가될때
	@Override
	public void attributeAdded(HttpSessionBindingEvent se) {
		if (LOGIN_ID.equals(se.getName())) {
			login((String)se.getValue(), se.getSession().getServletContext());
		}
	}
	
	// 세션 삭제시
	@Override
	public void attributeRemoved(HttpSessionBindingEvent se) {
		if (LOGIN_ID.equals(se.getName())) {
			logout((String)se.getValue());
		}
	}
	
	// 로그인 상태에서 다른 계정으로 로그인할때 (getValue()는 바뀌기 전의 값)
	@Override
	public void attributeReplaced(HttpSessionBindingEvent se) {
		if (LOGIN_ID.equals(se.getName())) {
			logout((String)se.getValue());
			login((String)se.getSession().getAttribute(LOGIN_ID), se.getSession().getServletContext());
		}
	}
	
	private synchronized void login(String accountId, ServletContext context) {
		// 세션에서 가져온 loginId 값으로 해당 계정의 이름과 이미지 uuid를 가져옴
		Account account = connectorService.selectAccountNameAndImage(accountId);
		
		// 관리자는 조회되지 않으므로 접속자 현황에 표시하지 않음
		if (account == null) {
			return;
		}
		connector.put(accountId, account);
		sessionCount.merge(accountId, 1, Integer::sum);
		context.setAttribute("connector", connector);
	}
	
	private synchronized void logout(String accountId) {
		// 해당 계정이 모두 로그아웃 되면 접속자 현황에서 삭제
		if (sessionCount.computeIfPresent(accountId, (id, count) -> count > 1 ? count - 1 : null) == null) {
			connector.remove(accountId);
		}
	}
}
