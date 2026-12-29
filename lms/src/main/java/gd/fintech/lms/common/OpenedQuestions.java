package gd.fintech.lms.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.http.HttpSession;

// 비밀번호를 확인한 비밀글을 세션에 보관 (질문 조회, 댓글, 첨부파일 권한 확인에 사용)
public final class OpenedQuestions {
	private static final String NAME = "openedQuestions";
	
	private OpenedQuestions() {
	}
	
	// 작성자가 비밀번호를 바꾸면 다시 확인하도록 확인 당시에 저장된 값도 함께 보관
	public static void add(HttpSession session, int questionNo, String savedPassword) {
		synchronized (session) {
			if (session.getAttribute(NAME) == null) {
				session.setAttribute(NAME, new ConcurrentHashMap<Integer, String>());
			}
		}
		@SuppressWarnings("unchecked")
		Map<Integer, String> opened = (Map<Integer, String>)session.getAttribute(NAME);
		opened.put(questionNo, savedPassword);
	}
	
	// 비밀글이 아니거나, 비밀번호를 확인한 비밀글인지 확인 (0은 이전 화면에서 비밀번호가 없는 글을 뜻하던 값)
	public static boolean isOpen(HttpSession session, int questionNo, String savedPassword) {
		return savedPassword == null || savedPassword.isEmpty() || savedPassword.equals("0")
				|| session.getAttribute(NAME) instanceof Map<?, ?> opened && savedPassword.equals(opened.get(questionNo));
	}
}
