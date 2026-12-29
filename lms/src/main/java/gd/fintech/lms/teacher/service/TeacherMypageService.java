package gd.fintech.lms.teacher.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.teacher.mapper.TeacherMypageMapper;
import gd.fintech.lms.vo.Career;
import gd.fintech.lms.vo.License;
import gd.fintech.lms.vo.MypageImage;
import gd.fintech.lms.vo.Teacher;
import gd.fintech.lms.vo.TeacherForm;

@Service
@Transactional
public class TeacherMypageService {
	@Autowired private TeacherMypageMapper teacherMypageMapper;
	@Autowired private FileStore fileStore;
	private static final Logger log = LoggerFactory.getLogger(TeacherMypageService.class);
	
	
	// 강사 마이페이지 정보
	public Teacher selectTeacherMypage(String accountId) {
		
		return teacherMypageMapper.selectTeacherMypage(accountId);
	}
	
	// 강사 이미지 조회
	public MypageImage selectManagerImage(String accountId) {
		
		return teacherMypageMapper.selectMypageImage(accountId);
	}
	
	// 강사 마이페이지 정보 수정
	public void updateTeacherMypage(TeacherForm teacherForm) {
		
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
		
		log.debug(teacher.toString());
		teacherMypageMapper.updateTeacherMypage(teacher);
		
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
		
		teacherMypageMapper.insertTeacherMypageCareer(career);
		teacherMypageMapper.updateTeacherUpdatedate(career.getAccountId());
	}
	
	// 강사 마이페이지 경력 삭제
	public void deleteTeacherMypageCareer(int careerNo, String accountId) {
		
		Access.changed(teacherMypageMapper.deleteTeacherMypageCareer(careerNo, accountId));
		teacherMypageMapper.updateTeacherUpdatedate(accountId);
	}
	
	// 강사 마이페이지 자격증 추가
	public void insertTeacherMypageLicense(License license) {
		teacherMypageMapper.insertTeacherMypageLicense(license);
		teacherMypageMapper.updateTeacherUpdatedate(license.getAccountId());
	}
	
	// 강사 마이페이지 자격증 삭제
	public void deleteTeacherMypageLicense(int licenseNo, String accountId) {
		Access.changed(teacherMypageMapper.deleteTeacherMypageLicense(licenseNo, accountId));
		teacherMypageMapper.updateTeacherUpdatedate(accountId);
	}
}
