package gd.fintech.lms.teacher.restservice;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.mapper.AccessMapper;
import gd.fintech.lms.teacher.restmapper.TeacherAttendanceRestMapper;

@Service
public class TeacherAttendanceRestService {
	@Autowired TeacherAttendanceRestMapper teacherAttendanceRestMapper;
	@Autowired AccessMapper accessMapper;
	
	// 학생 출석 상태 입력
	public void insertAttendance(Map<String, Object> map) {
		// 해당 강좌의 수강생이 아니면 중단
		Access.check(accessMapper.isLectureStudent((int)map.get("lectureNo"), (String)map.get("accountId")));
		
		teacherAttendanceRestMapper.insertAttendance(map);
	}
	
	// 학생 출석 상태 변경
	public void updateAttendance(Map<String, Object> map) {
		Access.changed(teacherAttendanceRestMapper.updateAttendance(map));
	}
}
