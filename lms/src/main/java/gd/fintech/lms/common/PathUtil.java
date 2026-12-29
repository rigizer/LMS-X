package gd.fintech.lms.common;

import java.io.File;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PathUtil {

	private final File uploadDir;
	
	public PathUtil(@Value("${lms.upload.dir}") String uploadDir) {
		// transferTo()는 상대 경로를 임시 폴더 기준으로 처리하므로 절대 경로로 변환
		this.uploadDir = new File(uploadDir).getAbsoluteFile();
	}
	
	// 업로드 최상위 폴더
	public File getUploadDir() {
		return uploadDir;
	}
	
	// 업로드 종류별 폴더 경로 (폴더가 없으면 생성)
	public String PATH(String dirName, HttpServletRequest request) {
		File dir = new File(uploadDir, dirName);
		dir.mkdirs();
		return dir.getPath() + File.separator;
	}
}
