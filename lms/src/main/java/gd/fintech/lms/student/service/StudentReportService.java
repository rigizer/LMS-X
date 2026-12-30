package gd.fintech.lms.student.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.common.NoticeException;
import gd.fintech.lms.mapper.LoginMapper;
import gd.fintech.lms.student.mapper.StudentReportFileMapper;
import gd.fintech.lms.student.mapper.StudentReportMapper;
import gd.fintech.lms.vo.Report;
import gd.fintech.lms.vo.ReportSubmit;
import gd.fintech.lms.vo.ReportSubmitFile;
import gd.fintech.lms.vo.ReportSubmitForm;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentReportService {
	private final StudentReportMapper studentReportMapper;
	private final StudentReportFileMapper studentReportFileMapper;
	private final LoginMapper loginMapper;
	private final FileStore fileStore;
	
	// 과제 제출 (입력)
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void insertReportSubmit(ReportSubmitForm reportSubmitForm, int lectureNo) {
		// 같은 학생의 중복 제출은 계정을 잠가 차례로 처리
		Access.found(loginMapper.selectLoginAccountForUpdate(reportSubmitForm.getAccountId()));
		checkSubmitPeriod(reportSubmitForm.getReportNo(), lectureNo);
		
		// 과제 내용 추가
		ReportSubmit reportSubmit = new ReportSubmit();
		reportSubmit.setReportNo(reportSubmitForm.getReportNo());
		reportSubmit.setAccountId(reportSubmitForm.getAccountId());
		reportSubmit.setReportSubmitWriter(reportSubmitForm.getReportSubmitWriter());
		reportSubmit.setReportSubmitTitle(reportSubmitForm.getReportSubmitTitle());
		reportSubmit.setReportSubmitContent(reportSubmitForm.getReportSubmitContent());
		// 이미 제출한 과제는 수정만 가능
		if (selectReportSubmitOne(reportSubmit) != null) {
			throw new NoticeException(HttpStatus.CONFLICT, "이미 제출한 과제입니다.");
		}
		studentReportMapper.insertReportSubmit(reportSubmit);
		
		// 첨부파일 저장
		insertReportFile(reportSubmit.getReportSubmitNo(), reportSubmitForm.getReportSubmitFileList());
	}
	
	// 첨부파일 저장과 정보 추가
	private void insertReportFile(int reportSubmitNo, List<MultipartFile> reportSubmitFileList) {
		if (reportSubmitFileList == null) {
			return;
		}
		for (MultipartFile mf : reportSubmitFileList) {
			if (FileStore.isEmpty(mf)) {
				continue;
			}
			FileStore.StoredFile storedFile = fileStore.save("reportSubmitFile", mf);
			
			ReportSubmitFile rsf = new ReportSubmitFile();
			rsf.setReportSubmitNo(reportSubmitNo);
			rsf.setReportSubmitFileOriginal(storedFile.original());
			rsf.setReportSubmitFileUuid(storedFile.uuid());
			rsf.setReportSubmitFileSize(storedFile.size());
			rsf.setReportSubmitFileType(storedFile.type());
			studentReportFileMapper.insertReportSubmitFile(rsf);
		}
	}
	
	// 과제 제출 기간인지 확인 (해당 강좌의 과제가 아닌 경우도 false)
	public boolean isSubmitPeriod(int reportNo, int lectureNo) {
		return studentReportMapper.isSubmitPeriod(reportNo, lectureNo);
	}
	
	private void checkSubmitPeriod(int reportNo, int lectureNo) {
		if (!isSubmitPeriod(reportNo, lectureNo)) {
			throw new NoticeException(HttpStatus.FORBIDDEN, "과제 제출 기간이 아닙니다.");
		}
	}
	
	// 강사가 출제한 과제 목록
	public List<Report> selectReportListByPage(Map<String, Object> map){
		return studentReportMapper.selectReportListByPage(map);
	}
	// 강사가 출제한 과제 개수
	public int selectStudentReportListEndPage(int classNo){
		return studentReportMapper.selectReportListCount(classNo);	
	}
	// 과제 상세보기
	public Report selectReportOne(int reportNo, int lectureNo) {
		return Access.found(studentReportMapper.selectReportOne(reportNo, lectureNo));
	}
	// 제출한 과제 상세보기
	public ReportSubmit selectReportSubmitOne(ReportSubmit reportSubmit) {
		return studentReportMapper.selectReportSubmitOne(reportSubmit);
	}
	
	// 과제 제출 수정
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void updateReportSubmit(ReportSubmitForm reportSubmitForm, int lectureNo) {
		checkSubmitPeriod(reportSubmitForm.getReportNo(), lectureNo);
		
		// 과제 내용 추가
		ReportSubmit reportSubmit = new ReportSubmit();
		reportSubmit.setReportSubmitNo(reportSubmitForm.getReportSubmitNo());
		reportSubmit.setReportNo(reportSubmitForm.getReportNo());
		reportSubmit.setAccountId(reportSubmitForm.getAccountId());
		reportSubmit.setReportSubmitTitle(reportSubmitForm.getReportSubmitTitle());
		reportSubmit.setReportSubmitContent(reportSubmitForm.getReportSubmitContent());
		Access.changed(studentReportMapper.updateReportSubmit(reportSubmit));
		
		// 첨부파일 저장
		insertReportFile(reportSubmit.getReportSubmitNo(), reportSubmitForm.getReportSubmitFileList());
	}
	
	// 과제 제출 삭제하기
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public void deleteReportSubmit(int reportSubmitNo, int reportNo, int lectureNo, String accountId) {
		checkSubmitPeriod(reportNo, lectureNo);
		
		// 본인이 제출한 과제가 아니면 중단
		ReportSubmit reportSubmit = new ReportSubmit();
		reportSubmit.setReportNo(reportNo);
		reportSubmit.setAccountId(accountId);
		Access.check(Access.found(selectReportSubmitOne(reportSubmit)).getReportSubmitNo() == reportSubmitNo);
		
		// 삭제하는 동안 첨부파일이 추가되지 않도록 잠금
		Access.found(studentReportMapper.selectReportSubmitNoForUpdate(reportSubmitNo, accountId));
		
		// DB 삭제
		List<String> fileNameList= studentReportFileMapper.selectReportSubmitFileName(reportSubmitNo);
		studentReportFileMapper.deleteReportSubmitFile(reportSubmitNo);
		Access.changed(studentReportMapper.deleteReportSubmit(reportSubmitNo, accountId));
		
		// 실제 파일 삭제
		for(String fn : fileNameList) {
			fileStore.delete("reportSubmitFile", fn);
		}
	}
}
