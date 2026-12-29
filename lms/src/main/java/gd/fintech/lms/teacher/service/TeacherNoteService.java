package gd.fintech.lms.teacher.service;

import gd.fintech.lms.common.Access;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gd.fintech.lms.teacher.mapper.TeacherNoteMapper;
import gd.fintech.lms.vo.Note;

@Service
@Transactional
public class TeacherNoteService {
	@Autowired private TeacherNoteMapper teacherNoteMapper;
	
	// Logger 사용
	private final Logger logger = LoggerFactory.getLogger(getClass());
	
	// 쪽지 수신함
	public List<Note> selectNoteReceiveListByPage(String teacherId, int beginRow, int rowPerPage, String searchText) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("teacherId", teacherId);		// 강사 ID
		map.put("beginRow", beginRow);			// 시작 데이터
		map.put("rowPerPage", rowPerPage);		// 한 페이지당 표시할 데이터 수
		map.put("searchText", searchText);		// 검색 키워드
		
		List<Note> noteReceiveList = teacherNoteMapper.selectNoteReceiveListByPage(map);
		
		// [Logger] 쪽지 수신 목록(noteReceiveList)
		logger.trace("noteReceiveList[" + noteReceiveList + "]");
		
		return noteReceiveList;
	}
	
	// 쪽지 수신함 총 데이터 수
	public int selectTeacherNoteReceiveCount(String teacherId, String searchText) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("teacherId", teacherId);		// 강사 ID
		map.put("searchText", searchText);		// 검색 키워드
		return teacherNoteMapper.selectTeacherNoteReceiveCount(map);
	}
	
	// 쪽지 발신함
	public List<Note> selectNoteDispatchListByPage(String teacherId, int beginRow, int rowPerPage, String searchText) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("teacherId", teacherId);		// 강사 ID
		map.put("beginRow", beginRow);			// 시작 데이터
		map.put("rowPerPage", rowPerPage);		// 한 페이지당 표시할 데이터 수
		map.put("searchText", searchText);		// 검색 키워드
		
		List<Note> noteDispatchList = teacherNoteMapper.selectNoteDispatchListByPage(map);
		
		// [Logger] 쪽지 발신 목록(noteDispatchList)
		logger.trace("noteDispatchList[" + noteDispatchList + "]");
		
		return noteDispatchList;
	}
	
	// 쪽지 발신함 총 데이터 수
	public int selectTeacherNoteDispatchCount(String teacherId, String searchText) {	
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("teacherId", teacherId);		// 강사 ID
		map.put("searchText", searchText);		// 검색 키워드
		return teacherNoteMapper.selectTeacherNoteDispatchCount(map);
	}

	// 쪽지 상세보기 - 수신함에서
	public Note selectNoteReceiveOne(int noteNo, String accountId) {
		Note note = Access.found(teacherNoteMapper.selectNoteOne(noteNo, accountId, "receiver"));
		teacherNoteMapper.updateNoteIsRead(noteNo, accountId); 	// 읽음 상태로 변경
		return note;
	}
	
	// 쪽지 상세보기 - 발신함에서
	public Note selectNoteDispatchOne(int noteNo, String accountId) {
		return Access.found(teacherNoteMapper.selectNoteOne(noteNo, accountId, "dispatcher"));
	}

	// 쪽지 보내기
	public int insertNote(Note note) {
		return teacherNoteMapper.insertNote(note);
	}
	
	// 쪽지 삭제하기
	public void deleteNote(int noteNo, String accountId, String noteDelete) {
		// 해당 쪽지의 삭제 상태 가져오기 (본인의 쪽지가 아니면 중단)
		String noteDeleteState = Access.found(teacherNoteMapper.selectNoteDelete(noteNo, accountId, noteDelete));
		// 미삭제 상태라면
		if (noteDeleteState.equals("none")) {
			teacherNoteMapper.updateNoteDelete(noteNo, accountId, noteDelete);
		// 상대방이 이미 삭제한 상태라면
		} else {
			teacherNoteMapper.deleteNote(noteNo, accountId, noteDelete);
		}
	}
	
}
