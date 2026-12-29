package gd.fintech.lms.manager.service;

import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.manager.mapper.ManagerSubjectMapper;
import gd.fintech.lms.vo.Subject;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerSubjectService {
	private final ManagerSubjectMapper managerSubjectMapper;
	
	public List<Subject> getSubjectList() {
		return managerSubjectMapper.selectSubjectList();
	}
	
	public List<Subject> getSubjectListByPage(Map<String, Object> map) {
		return managerSubjectMapper.selectSubjectListByPage(map);
	}
	
	public int getCountSubject(int rowPerPage) {
		return managerSubjectMapper.selectSubjectCount();
	}
	
	public int insertSubject(Subject subject) {
		return managerSubjectMapper.insertSubject(subject);
	}
	
	// 강좌에서 사용 중이면 삭제할 수 없음
	public int deleteSubject(int subjectNo) {
		try {
			return managerSubjectMapper.deleteSubject(subjectNo);
		} catch (DataIntegrityViolationException e) {
			throw new NoticeException(HttpStatus.CONFLICT, "강좌에서 사용 중인 과목은 삭제할 수 없습니다.");
		}
	}
	
	public int updateSubject(Subject subject) {
		return managerSubjectMapper.updateSubject(subject);
	}
	
	public Subject getSubjectOne(int subjectNo) {
		return managerSubjectMapper.selectSubjectOne(subjectNo);
	}
}
