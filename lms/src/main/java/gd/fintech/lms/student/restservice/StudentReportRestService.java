package gd.fintech.lms.student.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.student.restmapper.StudentReportRestMapper;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentReportRestService {
	private final StudentReportRestMapper studentReportRestMapper;
	private final FileStore fileStore;
	
	// 본인 과제의 첨부파일 다운로드 횟수 증가
	public int updateReportSubmitFileCount(String uuid, String accountId) {
		Access.changed(studentReportRestMapper.updateReportSubmitFileCount(uuid, accountId));
		return studentReportRestMapper.selectReportSubmitFileCount(uuid);
	}
	
	// 본인 과제의 첨부파일 한개 삭제 (제출 기간에만 가능)
	public int deleteReportSubmitFileOne(String uuid, String accountId) {
		int rows = studentReportRestMapper.deleteReportSubmitFileOne(uuid, accountId);
		Access.changed(rows);
		fileStore.delete("reportSubmitFile", uuid);
		return rows;
	}
	
	// 해당 과제가 제출 기간 인지
	public int selectCheckReportSubmitDate(int reportNo) {
		return studentReportRestMapper.selectCheckReportSubmitDate(reportNo);
	}
}
