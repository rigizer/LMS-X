package gd.fintech.lms.manager.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.common.MemberRules;
import gd.fintech.lms.mapper.LoginMapper;
import gd.fintech.lms.manager.mapper.ManagerMypageMapper;
import gd.fintech.lms.vo.Career;
import gd.fintech.lms.vo.License;
import gd.fintech.lms.vo.Manager;
import gd.fintech.lms.vo.ManagerForm;
import gd.fintech.lms.vo.MypageImage;

@Service
@Transactional
@RequiredArgsConstructor
public class ManagerMypageService {
	private final ManagerMypageMapper managerMypageMapper;
	private final LoginMapper loginMapper;
	private final FileStore fileStore;
	
	
	// 운영자 마이페이지 정보
	public Manager selectManagerMypage(String accountId) {
		
		return managerMypageMapper.selectManagerMypage(accountId);
	}
	// 운영자 이미지 조회
	public MypageImage selectManagerImage(String accountId) {
		
		return managerMypageMapper.selectMypageImage(accountId);
	}
	
	// 운영자 마이페이지 정보 수정
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void updateManagerMypage(ManagerForm managerForm) {
		MemberRules.checkName(managerForm.getManagerName());
		lockAccount(managerForm.getManagerId());
		Manager manager = new Manager();
		manager.setManagerId(managerForm.getManagerId());
		manager.setManagerEmail(managerForm.getManagerEmail());
		manager.setManagerName(managerForm.getManagerName());
		manager.setManagerPhone(managerForm.getManagerPhone());
		manager.setManagerGender(managerForm.getManagerGender());
		manager.setManagerBirth(managerForm.getManagerBirth());
		manager.setManagerAddressMain(managerForm.getManagerAddressMain());
		manager.setManagerAddressSub(managerForm.getManagerAddressSub());
		
		Access.changed(managerMypageMapper.updateManagerMypage(manager));
		
		MultipartFile mf = managerForm.getManagerImage();
		
		// 입력한 첨부파일 이미지가 있다면
		if (!FileStore.isEmpty(mf)) {
			String accountId = managerForm.getManagerId();
			FileStore.StoredFile storedFile = fileStore.saveImage("mypageImage", mf);
			
			// 기존에 있던 이미지 삭제
			MypageImage oldImage = managerMypageMapper.selectMypageImage(accountId);
			if (oldImage != null) {
				managerMypageMapper.deleteMypageImage(accountId);
				fileStore.delete("mypageImage", oldImage.getMypageImageUuid());
			}
			
			// 데이터베이스에 이미지정보 추가
			MypageImage mypageImage = new MypageImage();
			mypageImage.setAccountId(accountId);
			mypageImage.setMypageImageUuid(storedFile.uuid());
			mypageImage.setMypageImageSize(storedFile.size());
			mypageImage.setMypageImageOriginal(storedFile.original());
			mypageImage.setMypageImageType(storedFile.type());
			managerMypageMapper.insertManagerMypageImage(mypageImage);
		}
		
	}
	
	// 운영자 마이페이지 경력 추가
	public void insertManagerMypageCareer(Career career) {
		lockAccount(career.getAccountId());
		
		managerMypageMapper.insertManagerMypageCareer(career);
		Access.changed(managerMypageMapper.updateManagerUpdatedate(career.getAccountId()));
	}
	
	// 운영자 마이페이지 경력 삭제
	public void deleteManagerMypageCareer(int careerNo, String accountId) {
		lockAccount(accountId);
		
		Access.changed(managerMypageMapper.deleteManagerMypageCareer(careerNo, accountId));
		Access.changed(managerMypageMapper.updateManagerUpdatedate(accountId));
	}
	
	// 운영자 마이페이지 자격증 추가
	public void insertManagerMypageLicense(License license) {
		lockAccount(license.getAccountId());
		managerMypageMapper.insertManagerMypageLicense(license);
		Access.changed(managerMypageMapper.updateManagerUpdatedate(license.getAccountId()));
	}
	
	// 운영자 마이페이지 자격증 삭제
	public void deleteManagerMypageLicense(int licenseNo, String accountId) {
		lockAccount(accountId);
		Access.changed(managerMypageMapper.deleteManagerMypageLicense(licenseNo, accountId));
		Access.changed(managerMypageMapper.updateManagerUpdatedate(accountId));
	}
	
	// 탈퇴 처리와 같은 순서로 계정을 먼저 잠금 (탈퇴한 회원은 이후 갱신에서 404)
	private void lockAccount(String accountId) {
		Access.found(loginMapper.selectLoginAccountForUpdate(accountId));
	}
}
