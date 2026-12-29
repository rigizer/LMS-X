package gd.fintech.lms.teacher.restmapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TeacherLectureArchiveRestMapper {
	// 강좌 자료실 파일 다운 횟수 증가
	public int updateLectureArchiveFileCount(@Param("uuid") String uuid, @Param("lectureNo") int lectureNo);
	
	// 강좌 자료실 파일 다운 횟수 가져오기
	public int selectLectureArchiveFileCount(String uuid);
	
	// 강좌 자료실 첨부파일 단일 삭제
	public int deleteArchiveFileOne(@Param("uuid") String uuid, @Param("lectureNo") int lectureNo);
}
