package gd.fintech.lms.teacher.restservice;

import java.util.Map;
import java.util.Set;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.mapper.AccessMapper;
import gd.fintech.lms.teacher.restmapper.TeacherAttendanceRestMapper;

@Service
@RequiredArgsConstructor
public class TeacherAttendanceRestService {
	private static final Set<String> STATES = Set.of("출석", "결석", "외출", "조퇴", "지각");
	
	private final TeacherAttendanceRestMapper teacherAttendanceRestMapper;
	private final AccessMapper accessMapper;
	
	// 학생 출석 상태 입력 (이미 입력한 날짜이면 409)
	public void insertAttendance(Map<String, Object> map) {
		// 해당 강좌의 수강생이 아니면 중단
		Access.check(accessMapper.isLectureStudent((int)map.get("lectureNo"), (String)map.get("accountId")));
		
		checkState(map);
		
		try {
			teacherAttendanceRestMapper.insertAttendance(map);
		} catch (DuplicateKeyException e) {
			throw new NoticeException(HttpStatus.CONFLICT, "이미 출석 상태를 입력한 날짜입니다. 화면을 새로고침해 주세요.");
		}
	}
	
	// 학생 출석 상태 변경
	public void updateAttendance(Map<String, Object> map) {
		checkState(map);
		Access.changed(teacherAttendanceRestMapper.updateAttendance(map));
	}
	
	private void checkState(Map<String, Object> map) {
		if (!STATES.contains(map.get("attendanceState"))) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "출석 상태가 올바르지 않습니다.");
		}
	}
}
