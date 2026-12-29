package gd.fintech.lms.student.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import gd.fintech.lms.vo.Note;

@Mapper
public interface StudentNoteMapper {
	// 쪽지 수신 목록 가져오기
	public List<Note> selectNoteReceiveListByPage(Map<String, Object> map);
	
	// 쪽지 수신 개수
	public int selectNoteReceiveListCount(Map<String, Object> map);
	
	// 쪽지 발신 목록 가져오기
	public List<Note> selectNoteDispatchListByPage(Map<String, Object> map);
	
	// 쪽지 수신 개수
	public int selectNoteDispatchListCount(Map<String, Object> map);
	
	// 쪽지 상세보기
	public Note selectNoteOne(@Param("noteNo") int noteNo, @Param("accountId") String accountId, @Param("noteDelete") String noteDelete);
	
	// 쪽지 읽음 상태로 변경
	public int updateNoteIsRead(@Param("noteNo") int noteNo, @Param("accountId") String accountId);
	
	// 쪽지 보내기
	public int insertNote(Note note);
	
	// 쪽지 삭제 상태 확인
	public String selectNoteDelete(@Param("noteNo") int noteNo, @Param("accountId") String accountId, @Param("noteDelete") String noteDelete);
	
	// 쪽지 나에게만 삭제
	public int updateNoteDelete(@Param("noteNo") int noteNo, @Param("accountId") String accountId, @Param("noteDelete") String noteDelete);
	
	// 양쪽 다 해당 쪽지 삭제시 : 완전 삭제
	public int deleteNote(@Param("noteNo") int noteNo, @Param("accountId") String accountId, @Param("noteDelete") String noteDelete);
}
