package gd.fintech.lms.manager.service;

import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.manager.mapper.ManagerTextbookMapper;
import gd.fintech.lms.vo.Textbook;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerTextbookService {
	private final ManagerTextbookMapper managerTextbookMapper;
	
	public List<Textbook> getTextbookList() {
		return managerTextbookMapper.selectTextbookList();
	}
	
	public List<Textbook> getTextbookListByPage(Map<String, Object> map) {
		return managerTextbookMapper.selectTextbookListByPage(map);
	}
	
	public int getCountTextbook(int rowPerPage) {
		return managerTextbookMapper.selectTextbookCount();
	}
	
	public int insertTextbook(Textbook textbook) {
		return managerTextbookMapper.insertTextbook(textbook);
	}
	
	// 강좌에서 사용 중이면 삭제할 수 없음
	public int deleteTextbook(String textbookIsbn) {
		try {
			return managerTextbookMapper.deleteTextbook(textbookIsbn);
		} catch (DataIntegrityViolationException e) {
			throw new NoticeException(HttpStatus.CONFLICT, "강좌에서 사용 중인 교재는 삭제할 수 없습니다.");
		}
	}
	
	public int updateTextbook(Textbook textbook) {
		return managerTextbookMapper.updateTextbook(textbook);
	}
	
	public Textbook getTextbookOne(String textbookIsbn) {
		return managerTextbookMapper.selectTextbookOne(textbookIsbn);
	}
}
