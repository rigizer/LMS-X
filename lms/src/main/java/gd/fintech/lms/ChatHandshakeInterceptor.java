package gd.fintech.lms;

import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.mapper.AccessMapper;

// 로그인한 사용자만 채팅 연결 허용
@Component
@RequiredArgsConstructor
public class ChatHandshakeInterceptor implements HandshakeInterceptor {
	
	// 채팅 연결에 보관하는 로그인 세션 이름
	static final String HTTP_SESSION = "httpSession";
	
	private final AccessMapper accessMapper;
	
	@Override
	public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) {
		HttpSession session = request instanceof ServletServerHttpRequest servletRequest ? servletRequest.getServletRequest().getSession(false) : null;
		String loginId = session == null ? null : (String)session.getAttribute("loginId");
		Integer loginLevel = session == null ? null : (Integer)session.getAttribute("loginLevel");
		
		if (loginId == null || loginLevel == null || !accessMapper.isActiveAccount(loginId, loginLevel)) {
			response.setStatusCode(HttpStatus.FORBIDDEN);
			return false;
		}
		
		attributes.put(HTTP_SESSION, session);
		return true;
	}
	
	@Override
	public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
	}
}
