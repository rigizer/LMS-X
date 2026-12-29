package gd.fintech.lms.teacher.restservice;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.teacher.restmapper.TeacherNoteRestMapper;

@Service
@RequiredArgsConstructor
public class TeacherNoteRestService {
	private final TeacherNoteRestMapper teacherNoteRestMapper;
	
	// 검색으로 계정 목록 가져오기
	public List<Map<String, Object>> selectAccountList(String searchAccount){
		return teacherNoteRestMapper.selectAccountList(searchAccount);
	}
}
