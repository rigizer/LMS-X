package gd.fintech.lms.teacher.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.teacher.mapper.TeacherLectureStudentMapper;
import gd.fintech.lms.vo.Attendance;
import gd.fintech.lms.vo.LectureAndStudentAndClassRegistration;
import gd.fintech.lms.vo.License;

@Service
@Transactional
@RequiredArgsConstructor
public class TeacherLectureStudentService {
	private final TeacherLectureStudentMapper teacherLectureStudentMapper;
	
	public List<LectureAndStudentAndClassRegistration> selectTeacherLecutreStudentListByPage(Map<String, Object> map) {
		return teacherLectureStudentMapper.selectTeacherLectureStudentListByPage(map);
	}
	
	public LectureAndStudentAndClassRegistration getStudentOne(Map<String, Object> map) {
		return Access.found(teacherLectureStudentMapper.selectTeacherLectureStudentOne(map));
	}
	
	public int getTeacherLectureStudentCount(Map<String, Object> map) {
		return teacherLectureStudentMapper.selectTeacherLectureStudentCount(map);
	}
	
	public String getTeacherLectureStudentOneImage(String accountId) {
		String studentImage = teacherLectureStudentMapper.selectTeacherLecureStudentOneImage(accountId);
		if (studentImage == null) {
			studentImage = "default.png";
		}
		return studentImage;
	}
	
	public List<License> getTeacherLectureStudentOneLicense(String accountId) {
		return teacherLectureStudentMapper.selectTeacherLecureStudentOneLicese(accountId);
	}
	
	public List<Attendance> getTeacherAttendanceByStudentAndMonth (int lectureNo, int currentYear, int currentMonth, String accountId) {
		Map<String, Object> map = new HashMap<>();
		map.put("lectureNo", lectureNo);			// 강좌 고유번호
		map.put("currentYear", currentYear);		// 현재 년도
		map.put("currentMonth", currentMonth);		// 현재 월
		map.put("accountId", accountId);			// 학생 아이디
		
		return teacherLectureStudentMapper.selectTeacherAttendanceByStudentAndMonth(map);
	}
}
