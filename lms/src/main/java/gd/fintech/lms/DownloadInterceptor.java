package gd.fintech.lms;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import lombok.RequiredArgsConstructor;

import gd.fintech.lms.common.Access;
import gd.fintech.lms.common.FileStore;
import gd.fintech.lms.common.OpenedQuestions;
import gd.fintech.lms.mapper.AccessMapper;
import gd.fintech.lms.vo.DownloadFile;

// /resource/** 업로드 파일의 로그인과 권한 확인
@Component
@RequiredArgsConstructor
public class DownloadInterceptor implements HandlerInterceptor {
	private static final Set<String> FOLDERS = Set.of("questionFile", "reportSubmitFile", "archiveFile", "syllabusFile");
	// 브라우저에서 바로 표시하는 이미지
	private static final Set<String> IMAGES = Set.of("jpg", "jpeg", "png", "gif", "bmp", "webp");
	
	private final AccessMapper accessMapper;
	
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
		HttpSession session = request.getSession(false);
		String loginId = session == null ? null : (String)session.getAttribute("loginId");
		int loginLevel = session != null && session.getAttribute("loginLevel") instanceof Integer level ? level : 0;
		if (loginId == null || !accessMapper.isActiveAccount(loginId, loginLevel)) {
			response.sendRedirect(request.getContextPath() + "/login");
			return false;
		}
		
		// (폴더)/(저장 파일명) 형식만 허용
		String[] path = String.valueOf(request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE)).split("/", -1);
		boolean isProfile = path.length == 2 && path[0].equals("mypageImage") && (path[1].equals("default.png") || FileStore.isFileName(path[1]));
		boolean isAttachment = path.length == 2 && FOLDERS.contains(path[0]) && FileStore.isFileName(path[1]);
		Access.found(isProfile || isAttachment ? path : null);
		
		String original = path[1];
		if (isAttachment) {
			DownloadFile file = Access.found(accessMapper.selectDownloadFile(path[0], path[1]));
			Access.check(isAllowed(file, path[0], loginId, loginLevel, session));
			original = file.getOriginal();
		}
		
		response.setHeader("X-Content-Type-Options", "nosniff");
		response.setHeader(HttpHeaders.CACHE_CONTROL, "private, no-cache");
		String ext = path[1].substring(path[1].lastIndexOf('.') + 1);
		if (!IMAGES.contains(ext)) {
			response.setHeader(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(original, StandardCharsets.UTF_8).build().toString());
		}
		return true;
	}
	
	private boolean isAllowed(DownloadFile file, String folder, String loginId, int loginLevel, HttpSession session) {
		// 운영자, 관리자는 전체, 강사는 담당 강좌
		if (loginLevel == 3 || loginLevel == 4) {
			return true;
		}
		if (loginLevel == 2) {
			return accessMapper.isLectureTeacher(file.getLectureNo(), loginId);
		}
		// 학생은 본인이 올린 파일과 수강 강좌의 파일 (다른 학생의 과제와 열지 않은 비밀글은 제외)
		if (loginId.equals(file.getOwnerId())) {
			return true;
		}
		if (folder.equals("reportSubmitFile") || !OpenedQuestions.isOpen(session, file.getQuestionNo(), file.getQuestionPassword())) {
			return false;
		}
		return accessMapper.isLectureStudent(file.getLectureNo(), loginId);
	}
}
