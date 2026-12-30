package gd.fintech.lms.student.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.common.MemberRules;
import gd.fintech.lms.mapper.LoginMapper;
import gd.fintech.lms.student.mapper.StudentMypageMapper;
import gd.fintech.lms.vo.License;
import gd.fintech.lms.vo.MypageImage;
import gd.fintech.lms.vo.Student;
import gd.fintech.lms.vo.StudentForm;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentMypageService {
	private final StudentMypageMapper studentMypageMapper;
	private final LoginMapper loginMapper;
	private final FileStore fileStore;
	

	
	// 학생 마이페이지 정보
		public Student selectstudentMypage(String accountId) {
			
			return studentMypageMapper.selectStudentMypage(accountId);
		}
		
		// 학생 이미지 조회
		public MypageImage selectManagerImage(String accountId) {
			
			return studentMypageMapper.selectMypageImage(accountId);
		}
		
		// 학생 마이페이지 정보 수정
		@Transactional(isolation = Isolation.READ_COMMITTED)
		public void updatestudentMypage(StudentForm studentForm) {
			
			MemberRules.checkName(studentForm.getStudentName());
			lockAccount(studentForm.getStudentId());
			Student student = new Student();
			student.setStudentId(studentForm.getStudentId());
			student.setStudentEmail(studentForm.getStudentEmail());
			student.setStudentName(studentForm.getStudentName());
			student.setStudentPhone(studentForm.getStudentPhone());
			student.setStudentGender(studentForm.getStudentGender());
			student.setStudentBirth(studentForm.getStudentBirth());
			student.setStudentAddressMain(studentForm.getStudentAddressMain());
			student.setStudentAddressSub(studentForm.getStudentAddressSub());
			
			Access.changed(studentMypageMapper.updateStudentMypage(student));
			
			MultipartFile mf = studentForm.getStudentImage();
			
			// 입력한 첨부파일 이미지가 있다면
			if (!FileStore.isEmpty(mf)) {
				String accountId = studentForm.getStudentId();
				FileStore.StoredFile storedFile = fileStore.saveImage("mypageImage", mf);
				
				// 기존에 있던 이미지 삭제
				MypageImage oldImage = studentMypageMapper.selectMypageImage(accountId);
				if (oldImage != null) {
					studentMypageMapper.deleteMypageImage(accountId);
					fileStore.delete("mypageImage", oldImage.getMypageImageUuid());
				}
				
				// 데이터베이스에 이미지정보 추가
				MypageImage mypageImage = new MypageImage();
				mypageImage.setAccountId(accountId);
				mypageImage.setMypageImageUuid(storedFile.uuid());
				mypageImage.setMypageImageSize(storedFile.size());
				mypageImage.setMypageImageOriginal(storedFile.original());
				mypageImage.setMypageImageType(storedFile.type());
				studentMypageMapper.insertStudentMypageImage(mypageImage);
			}
		}
		
	
		
		// 학생 마이페이지 자격증 추가
		public void insertStudentMypageLicense(License license) {
			lockAccount(license.getAccountId());
			studentMypageMapper.insertStudentMypageLicense(license);
			Access.changed(studentMypageMapper.updateStudentUpdatedate(license.getAccountId()));
		}
		
		// 학생 마이페이지 자격증 삭제
		public void deleteStudentMypageLicense(int licenseNo, String accountId) {
			lockAccount(accountId);
			Access.changed(studentMypageMapper.deleteStudentMypageLicense(licenseNo, accountId));
			Access.changed(studentMypageMapper.updateStudentUpdatedate(accountId));
		}
		
		// 탈퇴 처리와 같은 순서로 계정을 먼저 잠금 (탈퇴한 회원은 이후 갱신에서 404)
		private void lockAccount(String accountId) {
			Access.found(loginMapper.selectLoginAccountForUpdate(accountId));
		}
}
