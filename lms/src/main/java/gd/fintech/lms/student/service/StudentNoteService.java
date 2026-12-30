package gd.fintech.lms.student.service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.student.mapper.StudentNoteMapper;
import gd.fintech.lms.vo.Note;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentNoteService {
	private final StudentNoteMapper studentNoteMapper;
	
	// 쪽지 수신 목록 가져오기
	public List<Note> selectNoteReceiveListByPage(Map<String, Object> map){
		return studentNoteMapper.selectNoteReceiveListByPage(map);
	}
	
	// 쪽지 수신 개수 가져오기
	public int selectNoteReceiveListCount(Map<String, Object> map) {
		return studentNoteMapper.selectNoteReceiveListCount(map);
	}
	
	// 쪽지 발신 목록 가져오기
	public List<Note> selectNoteDispatchListByPage(Map<String, Object> map){
		return studentNoteMapper.selectNoteDispatchListByPage(map);
	}
	
	// 쪽지 수신 개수
	public int selectNoteDispatchListCount(Map<String, Object> map) {
		return studentNoteMapper.selectNoteDispatchListCount(map);
	}
	
	// 쪽지 상세보기 - 수신함에서
	public Note selectNoteReceiveOne(int noteNo, String accountId) {
		// 먼저 조회하면 동시 요청에서 갱신이 거부되므로 갱신부터 실행 (볼 수 없는 쪽지이면 404로 함께 취소)
		studentNoteMapper.updateNoteIsRead(noteNo, accountId); 	// 읽음 상태로 변경
		return Access.found(studentNoteMapper.selectNoteOne(noteNo, accountId, "receiver"));
	}
	// 쪽지 상세보기 - 발신함에서
	public Note selectNoteDispatchOne(int noteNo, String accountId) {
		return Access.found(studentNoteMapper.selectNoteOne(noteNo, accountId, "dispatcher"));
	}
	
	// 쪽지 보내기
	public int insertNote(Note note) {
		return studentNoteMapper.insertNote(note);
	}
	
	// 쪽지 삭제하기
	public void deleteNote(int noteNo, String accountId, String noteDelete) {
		// 해당 쪽지의 삭제 상태 가져오기 (본인의 쪽지가 아니면 중단)
		String noteDeleteState = Access.found(studentNoteMapper.selectNoteDelete(noteNo, accountId, noteDelete));
		// 미삭제 상태라면
		if (noteDeleteState.equals("none")) {
			studentNoteMapper.updateNoteDelete(noteNo, accountId, noteDelete);
		// 상대방이 이미 삭제한 상태라면
		} else {
			studentNoteMapper.deleteNote(noteNo, accountId, noteDelete);
		}
	}
}
