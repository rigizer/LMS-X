package gd.fintech.lms.student.restservice;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.student.restmapper.StudentLectureRestMapper;
import gd.fintech.lms.vo.ClassRegistration;

@Service
@RequiredArgsConstructor
public class StudentLectureRestService {
	private final StudentLectureRestMapper studentLectureRestMapper;
	
	public boolean selectCheckClassRegistration(ClassRegistration classRegistration) {
		int cnt = studentLectureRestMapper.selectCheckClassRegistration(classRegistration);
		
		if (cnt == 0) {
			return true;
		}
		return false;
	}
	
}
