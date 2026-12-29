package gd.fintech.lms.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.mapper.ChatMapper;
import gd.fintech.lms.mapper.ConnectorMapper;
import gd.fintech.lms.vo.ChatList;
import gd.fintech.lms.vo.ChatroomList;

@Service 
@Transactional
@RequiredArgsConstructor
public class ChatService {
	private final ChatMapper chatMapper;
	private final ConnectorMapper connectorMapper;
	// 채팅방 목록 가져오기
	public List<ChatroomList> selectChatroomListAll(String accountId){
		return chatMapper.selectChatroomListAll(accountId);
	}
	// 채팅방 열기 (이미 채팅방이 있을경우 해당 채팅방 사용)
	public String openChatroom(String loginId, String person1Id, String person2Id) {
		// 본인이 참여하는 채팅방만 생성
		Access.check(loginId.equals(person1Id) || loginId.equals(person2Id));
		
		ChatroomList chatroomList = new ChatroomList();
		chatroomList.setChatroomPerson1Id(person1Id);
		chatroomList.setChatroomPerson2Id(person2Id);
		String chatroomUuid = chatMapper.selectCheckChatroomList(chatroomList);
		if (chatroomUuid != null) {
			return chatroomUuid;
		}
		
		// 이름은 주소 값이 아니라 회원 정보에서 조회
		chatroomList.setChatroomPerson1Name(Access.found(connectorMapper.selectAccountNameAndImage(person1Id)).getAccountName());
		chatroomList.setChatroomPerson2Name(Access.found(connectorMapper.selectAccountNameAndImage(person2Id)).getAccountName());
		chatroomList.setChatroomUuid(UUID.randomUUID().toString().replace("-", ""));
		chatMapper.insertChatroomList(chatroomList);
		return chatroomList.getChatroomUuid();
	}
	// 참여중인 채팅방 정보 가져오기 (참여자가 아니면 null)
	public ChatroomList selectChatroomList(String chatroomUuid, String accountId) {
		return chatMapper.selectChatroomList(chatroomUuid, accountId);
	}
	// 이전 채팅 내용 불러오기
	public List<ChatList> selectChatHistory(String chatroomUuid) {
		return chatMapper.selectChatHistory(chatroomUuid);
	}
	
}
