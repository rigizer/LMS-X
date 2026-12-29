package gd.fintech.lms.student.restmapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StudentLectureArchiveRestMapper {
	// 강좌 자료실 파일 다운 횟수 증가
	public int updateLectureArchiveFileCount(@Param("uuid") String uuid, @Param("accountId") String accountId);
	// 강좌 자료실 파일 다운 횟수 가져오기
	public int selectLectureArchiveFileCount(String uuid);
}
