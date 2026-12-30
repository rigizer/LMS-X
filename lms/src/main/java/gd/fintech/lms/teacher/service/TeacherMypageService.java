package gd.fintech.lms.teacher.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.common.MemberRules;
import gd.fintech.lms.mapper.LoginMapper;
import gd.fintech.lms.teacher.mapper.TeacherMypageMapper;
import gd.fintech.lms.vo.Career;
import gd.fintech.lms.vo.License;
import gd.fintech.lms.vo.MypageImage;
import gd.fintech.lms.vo.Teacher;
import gd.fintech.lms.vo.TeacherForm;

@Service
@Transactional
@RequiredArgsConstructor
public class TeacherMypageService {
	private final TeacherMypageMapper teacherMypageMapper;
	private final LoginMapper loginMapper;
	private final FileStore fileStore;
	
	
	// 강사 마이페이지 정보
	public Teacher selectTeacherMypage(String accountId) {
		
		return teacherMypageMapper.selectTeacherMypage(accountId);
	}
	
	// 강사 이미지 조회
	public MypageImage selectManagerImage(String accountId) {
		
		return teacherMypageMapper.selectMypageImage(accountId);
	}
	
	// 강사 마이페이지 정보 수정
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void updateTeacherMypage(TeacherForm teacherForm) {
		
		MemberRules.checkName(teacherForm.getTeacherName());
		lockAccount(teacherForm.getTeacherId());
		Teacher teacher = new Teacher();
		teacher.setTeacherId(teacherForm.getTeacherId());
		teacher.setTeacherEmail(teacherForm.getTeacherEmail());
		teacher.setTeacherName(teacherForm.getTeacherName());
		teacher.setTeacherPhone(teacherForm.getTeacherPhone());
		teacher.setTeacherGender(teacherForm.getTeacherGender());
		teacher.setTeacherBirth(teacherForm.getTeacherBirth());
		teacher.setTeacherAddressMain(teacherForm.getTeacherAddressMain());
		teacher.setTeacherAddressSub(teacherForm.getTeacherAddressSub());
		teacher.setTeacherInfo(teacherForm.getTeacherInfo());
		
		Access.changed(teacherMypageMapper.updateTeacherMypage(teacher));
		
		MultipartFile mf = teacherForm.getTeacherImage();
		
		// 입력한 첨부파일 이미지가 있다면
		if (!FileStore.isEmpty(mf)) {
			String accountId = teacherForm.getTeacherId();
			FileStore.StoredFile storedFile = fileStore.saveImage("mypageImage", mf);
			
			// 기존에 있던 이미지 삭제
			MypageImage oldImage = teacherMypageMapper.selectMypageImage(accountId);
			if (oldImage != null) {
				teacherMypageMapper.deleteMypageImage(accountId);
				fileStore.delete("mypageImage", oldImage.getMypageImageUuid());
			}
			
			// 데이터베이스에 이미지정보 추가
			MypageImage mypageImage = new MypageImage();
			mypageImage.setAccountId(accountId);
			mypageImage.setMypageImageUuid(storedFile.uuid());
			mypageImage.setMypageImageSize(storedFile.size());
			mypageImage.setMypageImageOriginal(storedFile.original());
			mypageImage.setMypageImageType(storedFile.type());
			teacherMypageMapper.insertTeacherMypageImage(mypageImage);
		}
	}
	
	// 강사 마이페이지 경력 추가
	public void insertTeacherMypageCareer(Career career) {
		lockAccount(career.getAccountId());
		
		teacherMypageMapper.insertTeacherMypageCareer(career);
		Access.changed(teacherMypageMapper.updateTeacherUpdatedate(career.getAccountId()));
	}
	
	// 강사 마이페이지 경력 삭제
	public void deleteTeacherMypageCareer(int careerNo, String accountId) {
		lockAccount(accountId);
		
		Access.changed(teacherMypageMapper.deleteTeacherMypageCareer(careerNo, accountId));
		Access.changed(teacherMypageMapper.updateTeacherUpdatedate(accountId));
	}
	
	// 강사 마이페이지 자격증 추가
	public void insertTeacherMypageLicense(License license) {
		lockAccount(license.getAccountId());
		teacherMypageMapper.insertTeacherMypageLicense(license);
		Access.changed(teacherMypageMapper.updateTeacherUpdatedate(license.getAccountId()));
	}
	
	// 강사 마이페이지 자격증 삭제
	public void deleteTeacherMypageLicense(int licenseNo, String accountId) {
		lockAccount(accountId);
		Access.changed(teacherMypageMapper.deleteTeacherMypageLicense(licenseNo, accountId));
		Access.changed(teacherMypageMapper.updateTeacherUpdatedate(accountId));
	}
	
	// 탈퇴 처리와 같은 순서로 계정을 먼저 잠금 (탈퇴한 회원은 이후 갱신에서 404)
	private void lockAccount(String accountId) {
		Access.found(loginMapper.selectLoginAccountForUpdate(accountId));
	}
}
