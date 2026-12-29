package gd.fintech.lms.manager.service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.manager.mapper.ManagerNoteMapper;
import gd.fintech.lms.vo.Note;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerNoteService {
	private final ManagerNoteMapper managerNoteMapper;
	
	// 쪽지 수신 목록 가져오기
	public List<Note> selectNoteReceiveListByPage(Map<String, Object> map) {
		return managerNoteMapper.selecteNoteReceiveListByPage(map);
	}
	
	// 쪽지 수신 개수 가져오기
	public int selectNoteReceiveListCount(String accountId) {
		return managerNoteMapper.selectNoteReceiveListCount(accountId);
	}
	
	// 쪽지 발신 목록 가져오기
	public List<Note> selectNoteDispatcherListByPage(Map<String, Object> map) {
		return managerNoteMapper.selectNoteDispatchListByPage(map);
	}
	
	// 쪽지 발신 개수 가져오기
	public int selectNoteDispatchListCount(String accountId) {
		return managerNoteMapper.selectNoteDispatchListCount(accountId);
	}
	
	// 수신함 쪽지 상세보기 
	// 쪽지 고유 번호(noteNo) 사용
	public Note selectNoteReceiveOne(int noteNo, String accountId) {
		// 먼저 조회하면 동시 요청에서 갱신이 거부되므로 갱신부터 실행 (볼 수 없는 쪽지이면 404로 함께 취소)
		managerNoteMapper.updateNoteIsRead(noteNo, accountId); 	// 읽음 상태로 변경
		return Access.found(managerNoteMapper.selectNoteOne(noteNo, accountId, "receiver"));
	}
	
	// 발신함 쪽지 상세보기
	// 쪽지 고유 번호(noteNo) 사용
	public Note selectNoteDispatchOne(int noteNo, String accountId) {
		return Access.found(managerNoteMapper.selectNoteOne(noteNo, accountId, "dispatcher"));
	}
	
	// 쪽지 보내기
	// Note 객체에 데이터를 저장
	public int insertNote(Note note) {
		return managerNoteMapper.insertNote(note);
	}
	
	// 쪽지 삭제하기
	// Note  객체에 데이터를 삭제
	public void deleteNote(int noteNo, String accountId, String noteDelete) {
		// 해당 쪽지의 삭제 상태 가져오기 (본인의 쪽지가 아니면 중단)
		String noteDeleteState = Access.found(managerNoteMapper.selectNoteDelete(noteNo, accountId, noteDelete));
		// 미삭제 상태라면
		if (noteDeleteState.equals("none")) {
			managerNoteMapper.updateNoteDelete(noteNo, accountId, noteDelete);
		// 상대방이 이미 삭제한 상태라면
		} else {
			managerNoteMapper.deleteNote(noteNo, accountId, noteDelete);
		}
	}
}
