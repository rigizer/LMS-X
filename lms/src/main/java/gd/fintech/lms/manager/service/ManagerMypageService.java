package gd.fintech.lms.manager.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.manager.mapper.ManagerMypageMapper;
import gd.fintech.lms.vo.Career;
import gd.fintech.lms.vo.License;
import gd.fintech.lms.vo.Manager;
import gd.fintech.lms.vo.ManagerForm;
import gd.fintech.lms.vo.MypageImage;

@Service
@Transactional
public class ManagerMypageService {
	@Autowired private ManagerMypageMapper managerMypageMapper;
	@Autowired private FileStore fileStore;
	
	private static final Logger log = LoggerFactory.getLogger(ManagerMypageService.class);
	
	// 운영자 마이페이지 정보
	public Manager selectManagerMypage(String accountId) {
		
		return managerMypageMapper.selectManagerMypage(accountId);
	}
	// 운영자 이미지 조회
	public MypageImage selectManagerImage(String accountId) {
		
		return managerMypageMapper.selectMypageImage(accountId);
	}
	
	// 운영자 마이페이지 정보 수정
	public void updateManagerMypage(ManagerForm managerForm) {
		Manager manager = new Manager();
		manager.setManagerId(managerForm.getManagerId());
		manager.setManagerEmail(managerForm.getManagerEmail());
		manager.setManagerName(managerForm.getManagerName());
		manager.setManagerPhone(managerForm.getManagerPhone());
		manager.setManagerGender(managerForm.getManagerGender());
		manager.setManagerBirth(managerForm.getManagerBirth());
		manager.setManagerAddressMain(managerForm.getManagerAddressMain());
		manager.setManagerAddressSub(managerForm.getManagerAddressSub());
		
		log.debug(manager.toString());
		managerMypageMapper.updateManagerMypage(manager);
		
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
		
		managerMypageMapper.insertManagerMypageCareer(career);
		managerMypageMapper.updateManagerUpdatedate(career.getAccountId());
	}
	
	// 운영자 마이페이지 경력 삭제
	public void deleteManagerMypageCareer(int careerNo, String accountId) {
		
		Access.changed(managerMypageMapper.deleteManagerMypageCareer(careerNo, accountId));
		managerMypageMapper.updateManagerUpdatedate(accountId);
	}
	
	// 운영자 마이페이지 자격증 추가
	public void insertManagerMypageLicense(License license) {
		managerMypageMapper.insertManagerMypageLicense(license);
		managerMypageMapper.updateManagerUpdatedate(license.getAccountId());
	}
	
	// 운영자 마이페이지 자격증 삭제
	public void deleteManagerMypageLicense(int licenseNo, String accountId) {
		Access.changed(managerMypageMapper.deleteManagerMypageLicense(licenseNo, accountId));
		managerMypageMapper.updateManagerUpdatedate(accountId);
	}
}
