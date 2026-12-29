package gd.fintech.lms.student.restmapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StudentSyllabusRestMapper {

	// 강의 계획서 첨부파일 다운로드 횟수 증가
	int updateStudentSyllabusFileCount(@Param("syllabusFileUuid") String syllabusFileUuid, @Param("accountId") String accountId);
	
	// 강의 계획서 첨부파일 다운로드 횟수 구하기
	int selectStudentSyllabusFileCount(String syllabusFileUuid);
}
