package gd.fintech.lms.student.restservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.student.restmapper.StudentReportRestMapper;

@Service
// 횟수 증가가 과제 행을 잠그지 않도록 READ_COMMITTED로 실행
@Transactional(isolation = Isolation.READ_COMMITTED)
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
		// 과제 삭제와 같은 순서로 과제를 먼저 잠금
		// 한 문장으로 합치면 잠금을 기다리는 사이 바뀐 행에서 1020 오류가 나므로 번호를 따로 조회
		int reportSubmitNo = Access.found(studentReportRestMapper.selectReportSubmitNoByFile(uuid));
		Access.found(studentReportRestMapper.selectReportSubmitNoForUpdate(reportSubmitNo, accountId));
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
