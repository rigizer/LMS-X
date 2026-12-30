package gd.fintech.lms.teacher.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.teacher.mapper.TeacherQuestionMapper;
import gd.fintech.lms.vo.Question;

@Service
@Transactional
@RequiredArgsConstructor
public class TeacherQuestionService {
	private final TeacherQuestionMapper teacherQuestionMapper;

	// 강좌 질문 게시판 목록 출력
	// 강좌 번호(lecureNo)
	public List<Question> getTeacherQuestionListByPage(int lectureNo, int beginRow, int rowPerPage){
		Map<String, Integer> map = Map.of(
				"lectureNo", lectureNo,	//강의실 고유 번호
				"beginRow", beginRow,	//시작 데이터
				"rowPerPage", rowPerPage);	// 한 페이지 당 표시할 데이터 수
		
		List<Question> teacherQuestionList = teacherQuestionMapper.selectTeacherQuestionListByPage(map);
		

		return teacherQuestionList;
	}
	
	// 질문 게시판에 있는 게시글 개수 계산
	// 강좌 번호(lectureNo) 사용
	public int getCountTeacherQuestion(int lectureNo) {
		return teacherQuestionMapper.selectTeacherQuestionListCount(lectureNo);
	}
	
	// 질문 게시판 상세보기
	// 질문 고유 번호(questionNo)
	public List<Question> selecteTeacherQuestionOne(int questionNo, int lectureNo) {
		List<Question> questionOne = teacherQuestionMapper.selecteTeacherQuestionOne(questionNo, lectureNo);
		
		return Access.found(questionOne.isEmpty() ? null : questionOne);
	}
	
	// 질문 게시판 상세보기 조회수 증가
	// 질문 고유 번호(questionNo)
	public void updateQuestionCountUp(int questionNo, int lectureNo) {
		Access.changed(teacherQuestionMapper.updateTeacherQuestionCountUp(questionNo, lectureNo));
	}
	
	// 질문 첨부파일 다운로드 횟수 증가
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public int updateQuestionFileCount(String uuid, int lectureNo) {
		Access.changed(teacherQuestionMapper.updateQuestionFileCount(uuid, lectureNo));
		return teacherQuestionMapper.selectQuestionFileCount(uuid);
	}
}
