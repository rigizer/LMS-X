package gd.fintech.lms.controller;

import java.util.List;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.service.ChatService;
import gd.fintech.lms.vo.ChatList;
import gd.fintech.lms.vo.ChatroomList;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatController {
	@Autowired ChatService chatService;
    // private final ChatRoomRepository chatRoomRepository;
	
    // 채팅방 목록
    @GetMapping("/auth/chatroomList")
    public String rooms(Model model, ServletRequest request){
		HttpSession session = ((HttpServletRequest)request).getSession();		
		String accountId = (String)session.getAttribute("loginId");
    	List<ChatroomList> chatroomList = chatService.selectChatroomListAll(accountId);
        model.addAttribute("chatroomList",chatroomList);
        return "/auth/chatroomList";
    }

    // 채팅 내용
    @GetMapping("/auth/rooms/{id}")
    public String room(@PathVariable String id, Model model, ServletRequest request){
		HttpSession session = ((HttpServletRequest)request).getSession();		
		String accountId = (String)session.getAttribute("loginId");
		// 채팅방 참여자가 아니면 중단
        ChatroomList chatroomList = Access.found(chatService.selectChatroomList(id, accountId));
        List<ChatList> chatList = chatService.selectChatHistory(id);
        List<ChatroomList> chatroomListAll = chatService.selectChatroomListAll(accountId);
        // model.addAttribute("room",room);
        model.addAttribute("chatroomList",chatroomList);
        model.addAttribute("chatList",chatList);
        model.addAttribute("chatroomListAll",chatroomListAll);
        return "/auth/room";
    }

    // 채팅방 생성
    @PostMapping("/auth/room/new/{chatroomPerson1Id}/{chatroomPerson1Name}/{chatroomPerson2Id}/{chatroomPerson2Name}")
    public String makeRoom(ServletRequest request,
    		@PathVariable String chatroomPerson1Id,
    		@PathVariable String chatroomPerson2Id){
		HttpSession session = ((HttpServletRequest)request).getSession();		
		String accountId = (String)session.getAttribute("loginId");
        return "redirect:/auth/rooms/" + chatService.openChatroom(accountId, chatroomPerson1Id, chatroomPerson2Id);
    }

}
