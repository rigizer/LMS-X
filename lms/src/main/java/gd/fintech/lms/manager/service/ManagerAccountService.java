package gd.fintech.lms.manager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.manager.mapper.ManagerAccountMapper;
import gd.fintech.lms.vo.Account;

@Service
@RequiredArgsConstructor
public class ManagerAccountService {
	private final ManagerAccountMapper managerAccountMapper;
	
	public List<Account> getAccountList() {
		return managerAccountMapper.selectAccountList();
	}
	
	public List<Account> getFaqAccountList() {
		return managerAccountMapper.selectFaqAccountList();
	}
}
