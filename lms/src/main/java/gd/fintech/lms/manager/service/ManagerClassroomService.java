package gd.fintech.lms.manager.service;

import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.manager.mapper.ManagerClassroomMapper;
import gd.fintech.lms.vo.Classroom;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerClassroomService {
	private final ManagerClassroomMapper managerClassroomMapper;
	
	public List<Classroom> getClassroomList() {
		return managerClassroomMapper.selectClassroomList();
	}
	
	public List<Classroom> getClassroomListByPage(Map<String, Object> map) {
		return managerClassroomMapper.selectClassroomListByPage(map);
	}
	
	public int getCountClassroom(int rowPerPage) {
		return managerClassroomMapper.selectClassroomCount();
	}
	
	public int insertClassroom(Classroom classroom) {
		return managerClassroomMapper.insertClassroom(classroom);
	}
	
	// 강좌에서 사용 중이면 삭제할 수 없음
	public int deleteClassroom(int classroomNo) {
		try {
			return managerClassroomMapper.deleteClassroom(classroomNo);
		} catch (DataIntegrityViolationException e) {
			throw new NoticeException(HttpStatus.CONFLICT, "강좌에서 사용 중인 강의실은 삭제할 수 없습니다.");
		}
	}
	
	public int updateClassroom(Classroom classroom) {
		return managerClassroomMapper.updateClassroom(classroom);
	}
	
	public Classroom getClassroomOne(int classroomNo) {
		return managerClassroomMapper.selectClassroomOne(classroomNo);
	}
}
