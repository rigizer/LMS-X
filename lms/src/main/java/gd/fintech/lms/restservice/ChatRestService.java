package gd.fintech.lms.restservice;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.restmapper.ChatRestMapper;
import gd.fintech.lms.service.ChatService;
import gd.fintech.lms.vo.ChatList;
import gd.fintech.lms.vo.ChatroomList;

@Service
@RequiredArgsConstructor
public class ChatRestService {
	private final ChatRestMapper chatRestMapper;
	private final ChatService chatService;
	
	// 사용자 검색
	public List<Map<String, Object>> selectAccountList(String searchAccount) {
		return chatRestMapper.selectAccountList(searchAccount);
	}
	
	// 채팅 내용 추가
	public int insertChatList(ChatList chatList, String loginId, String loginName) {
		// 채팅방 참여자가 아니면 중단
		ChatroomList chatroomList = Access.found(chatService.selectChatroomList(chatList.getChatroomUuid(), loginId));
		
		if (chatList.getChatText() == null || chatList.getChatText().isBlank()) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "메세지를 입력해 주세요.");
		}
		
		// chatReceive는 작성한 사람, chatSend는 상대방
		boolean isPerson1 = loginId.equals(chatroomList.getChatroomPerson1Id());
		chatList.setChatSendId(isPerson1 ? chatroomList.getChatroomPerson2Id() : chatroomList.getChatroomPerson1Id());
		chatList.setChatSendName(isPerson1 ? chatroomList.getChatroomPerson2Name() : chatroomList.getChatroomPerson1Name());
		chatList.setChatReceiveId(loginId);
		chatList.setChatReceiveName(loginName);
		return chatRestMapper.insertChatList(chatList);
	}

}
