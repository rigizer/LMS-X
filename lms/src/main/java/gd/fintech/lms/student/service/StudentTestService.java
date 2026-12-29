package gd.fintech.lms.student.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.student.mapper.StudentTestMapper;
import gd.fintech.lms.vo.Multiplechoice;
import gd.fintech.lms.vo.Test;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentTestService {
	private final StudentTestMapper studentTestMapper;
	// 평가 목록 가져오기
	public Test selectTestListByPage(Map<String, Object> map){
		return studentTestMapper.selectTestListByPage(map);
	}
	// 평가 상세보기
	public List<Multiplechoice> selectTestOne(Map<String, Object> map){
		// 시작 전에는 문제를 볼 수 없음
		if (!studentTestMapper.isTestStarted((int)map.get("lectureNo"))) {
			throw new NoticeException(HttpStatus.FORBIDDEN, "평가 기간이 아닙니다.");
		}
		return studentTestMapper.selectTestOne(map);
	}
	
	// 평가 - 문제 개수 가져오기
	public int selectMultiplechoiceCount(int lectureNo) {
		return studentTestMapper.selectMultiplechoiceCount(lectureNo);
	}
}
