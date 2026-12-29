package gd.fintech.lms.manager.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.manager.restmapper.ManagerTextbookRestMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerTextbookRestService {
	private final ManagerTextbookRestMapper managerTextbookRestMapper;
	
	// 중복 교재 ISBN 체크
	public String selectManagerTextbookCheck(String textbookIsbn) {
		
		String textbookIsbnCheck = managerTextbookRestMapper.selectTextbookOne(textbookIsbn);
			if (textbookIsbnCheck != null) {
				textbookIsbnCheck = "false";
			} 
			
		return textbookIsbnCheck;
	}
}
