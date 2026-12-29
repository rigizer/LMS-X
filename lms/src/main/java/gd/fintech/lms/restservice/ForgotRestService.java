package gd.fintech.lms.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.restmapper.ForgotRestMapper;
import gd.fintech.lms.vo.Manager;
import gd.fintech.lms.vo.Student;
import gd.fintech.lms.vo.Teacher;

@Service
@Transactional
@RequiredArgsConstructor
public class ForgotRestService {
	private final ForgotRestMapper forgotRestMapper;
	
	// 학생 정보 찾기 있으면 true , 없으면 false
	public String selectStudent(String email, String name, String phone) {
		Student student = new Student();
		student.setStudentEmail(email);
		student.setStudentName(name);
		student.setStudentPhone(phone);
		
		return String.valueOf(forgotRestMapper.selectStudent(student) != null);
	}
	
	// 강사 정보 찾기 있으면 true , 없으면 false
	public String selectTeacher(String email, String name, String phone) {
		Teacher teacher = new Teacher();
		teacher.setTeacherEmail(email);
		teacher.setTeacherName(name);
		teacher.setTeacherPhone(phone);
		
		return String.valueOf(forgotRestMapper.selectTeacher(teacher) != null);
	}
		
	// 운영자 정보 찾기 있으면 true , 없으면 false
	public String selectManager(String email, String name, String phone) {
		Manager manager = new Manager();
		manager.setManagerEmail(email);
		manager.setManagerName(name);
		manager.setManagerPhone(phone);
		
		return String.valueOf(forgotRestMapper.selectManager(manager) != null);
	}	
}
