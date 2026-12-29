package gd.fintech.lms;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import gd.fintech.lms.service.ChatService;
import gd.fintech.lms.vo.ChatMessage;
import gd.fintech.lms.vo.MessageType;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketHandler extends TextWebSocketHandler {
	private static final DateTimeFormatter CHAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	
	private final ChatService chatService;
	private final ObjectMapper objectMapper;
	
	// 채팅방 고유번호별 접속 목록 (연결 고유번호, 연결)
	private final Map<String, Map<String, WebSocketSession>> rooms = new ConcurrentHashMap<>();
	
	// 메세지 보낼때
	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
		// 작성자는 메세지 값이 아니라 로그인 세션 값을 사용
		HttpSession httpSession = (HttpSession)session.getAttributes().get(ChatHandshakeInterceptor.HTTP_SESSION);
		String writerId;
		String writerName;
		try {
			writerId = (String)httpSession.getAttribute("loginId");
			writerName = (String)httpSession.getAttribute("loginName");
		} catch (IllegalStateException e) {
			// 로그아웃 등으로 세션이 끝난 경우
			writerId = null;
			writerName = null;
		}
		
		ChatMessage chatMessage;
		try {
			chatMessage = objectMapper.readValue(message.getPayload(), ChatMessage.class);
		} catch (JacksonException e) {
			chatMessage = null;
		}
		
		if (writerId == null || chatMessage == null || chatMessage.getChatRoomId() == null || chatMessage.getType() == null) {
			session.close(CloseStatus.POLICY_VIOLATION);
			return;
		}
		String chatRoomId = chatMessage.getChatRoomId();
		
		// 새로운 세션(사용자)가 들어 왔을 시
		if (chatMessage.getType() == MessageType.ENTER) {
			// 채팅방 참여자가 아니면 연결 종료
			if (chatService.selectChatroomList(chatRoomId, writerId) == null) {
				session.close(CloseStatus.POLICY_VIOLATION);
				return;
			}
			// 한 연결은 하나의 채팅방에만 입장
			leave(session);
			WebSocketSession member = new ConcurrentWebSocketSessionDecorator(session, 5000, 256 * 1024);
			rooms.compute(chatRoomId, (id, members) -> {
				Map<String, WebSocketSession> room = members == null ? new ConcurrentHashMap<>() : members;
				room.put(session.getId(), member);
				return room;
			});
		}
		// 세션(사용자)이 떠날 때
		else if (chatMessage.getType() == MessageType.LEAVE) {
			leave(session);
		}
		// 채팅시
		else {
			Map<String, WebSocketSession> room = rooms.get(chatRoomId);
			// 입장하지 않은 채팅방에는 전송 불가
			if (room == null || !room.containsKey(session.getId())) {
				session.close(CloseStatus.POLICY_VIOLATION);
				return;
			}
			if (chatMessage.getMessage() == null) {
				return;
			}
			
			String chatDate = LocalDateTime.now(ZoneId.of("Asia/Seoul")).format(CHAT_DATE);
			String text = writerId + "," + writerName + "," + chatDate + "," + chatMessage.getMessage();
			
			// 새로운 메세지를 해당 채팅방에만 뿌림
			TextMessage textMessage = new TextMessage(objectMapper.writeValueAsString(text));
			for (WebSocketSession member : room.values()) {
				send(member, textMessage);
			}
		}
	}
	
	// 연결이 끊어졌을 때
	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		leave(session);
	}
	
	// 한 명에게 전송하지 못해도 나머지는 계속 전송
	private void send(WebSocketSession member, TextMessage textMessage) {
		try {
			member.sendMessage(textMessage);
		} catch (IOException | RuntimeException e) {
			log.warn("채팅 메세지 전송 실패 [{}]", e.getClass().getSimpleName());
			leave(member);
		}
	}
	
	// 접속 목록에서 제거하고, 남은 사람이 없으면 채팅방도 제거
	private void leave(WebSocketSession session) {
		for (String chatRoomId : rooms.keySet()) {
			rooms.computeIfPresent(chatRoomId, (id, members) -> {
				members.remove(session.getId());
				return members.isEmpty() ? null : members;
			});
		}
	}
}
