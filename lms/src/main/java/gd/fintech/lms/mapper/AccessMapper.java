package gd.fintech.lms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import gd.fintech.lms.vo.DownloadFile;

// 접근 권한 확인
@Mapper
public interface AccessMapper {
	// 활성화 상태인 계정인지 확인
	boolean isActiveAccount(@Param("accountId") String accountId, @Param("accountLevel") int accountLevel);
	
	// 강좌의 담당 강사인지 확인
	boolean isLectureTeacher(@Param("lectureNo") int lectureNo, @Param("accountId") String accountId);
	
	// 강좌의 수강이 승인된 학생인지 확인
	boolean isLectureStudent(@Param("lectureNo") int lectureNo, @Param("accountId") String accountId);
	
	// 첨부파일의 강좌, 작성자, 비밀글 비밀번호 (등록된 파일이 아니면 null)
	DownloadFile selectDownloadFile(@Param("folder") String folder, @Param("uuid") String uuid);
}
