package gd.fintech.lms.teacher.restmapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TeacherSyllabusRestMapper {
	// 계획서 다운로드 횟수 증가
	public int updateTeacherSyllabusCountUp(@Param("uuid") String uuid, @Param("lectureNo") int lectureNo);
	
	// 계획서 다운로드 횟수 가져오기
	public int selectTeacherSyllabusCountUp(String uuid);
}
