package gd.fintech.lms.restcontroller;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import gd.fintech.lms.restservice.ChatRestService;
import gd.fintech.lms.swagger.ResponseSchema.AccountItem;
import gd.fintech.lms.vo.ChatList;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.SchemaProperty;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Tag(name = "채팅", description = "채팅 상대 검색과 메세지 저장 (전송은 WebSocket 사용)")
@RestController
@RequiredArgsConstructor
public class ChatRestController {
	private final ChatRestService chatRestService;

	// 사용자 검색
	@Operation(summary = "채팅 상대 검색")
	@ApiResponse(responseCode = "200", description = "아이디 또는 이름에 검색어가 포함된 계정 (관리자 제외, 결과가 없으면 빈 목록)", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = AccountItem.class))))
	@GetMapping("/auth/chat/insertChatList/{searchAccount}")
	public List<Map<String, Object>> selectAccountList(@Parameter(description = "검색할 아이디 또는 이름의 일부", example = "01") @PathVariable(name="searchAccount") String searchAccount) {
		return chatRestService.selectAccountList(searchAccount);
	}
	// 채팅 내용 추가
	@Operation(summary = "채팅 메세지 저장", description = "보낸 사람과 받는 사람은 로그인 정보와 채팅방으로 정해집니다. 저장만 하고 상대방에게 전송하지는 않습니다.", requestBody = @RequestBody(required = true, content = @Content(mediaType = MediaType.APPLICATION_FORM_URLENCODED_VALUE, schema = @Schema(type = "object", requiredProperties = {"chatroomUuid", "chatText"}), schemaProperties = {
			@SchemaProperty(name = "chatroomUuid", schema = @Schema(type = "string", description = "채팅방 고유번호")),
			@SchemaProperty(name = "chatText", schema = @Schema(type = "string", description = "메세지 내용", example = "안녕하세요"))})))
	@ApiResponse(responseCode = "200", description = "저장 완료 (본문 없음)", useReturnTypeSchema = true)
	@ApiResponse(responseCode = "404", description = "채팅방이 없거나 참여자가 아님", content = @Content)
	@ApiResponse(responseCode = "400", description = "메세지 내용이 없음", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", example = "메세지를 입력해 주세요.")))
	@PostMapping("/auth/chat/insertChatList")
	public void insertChatList(@Parameter(hidden = true) ChatList chatList, HttpSession session) {
		chatRestService.insertChatList(chatList, (String)session.getAttribute("loginId"), (String)session.getAttribute("loginName"));
	}

}
