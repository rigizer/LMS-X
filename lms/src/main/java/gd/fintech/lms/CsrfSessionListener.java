package gd.fintech.lms;

import org.springframework.stereotype.Component;

import gd.fintech.lms.common.CsrfToken;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

// 세션이 만들어질 때 토큰도 함께 생성
@Component
public class CsrfSessionListener implements HttpSessionListener {
	
	@Override
	public void sessionCreated(HttpSessionEvent se) {
		CsrfToken.renew(se.getSession());
	}
}
