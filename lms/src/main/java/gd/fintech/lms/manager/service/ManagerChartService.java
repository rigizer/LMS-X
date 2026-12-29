package gd.fintech.lms.manager.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.manager.mapper.ManagerChartMapper;
import gd.fintech.lms.vo.Lecture;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerChartService {
	private final ManagerChartMapper managerChartMapper;
	public List<Lecture> getLecture(){
		return managerChartMapper.selectLecture();
	}
}
