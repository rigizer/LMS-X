package gd.fintech.lms.common;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.http.HttpSession;

// 비밀번호를 확인하고 연 비밀글 번호를 세션에 보관 (첨부파일 권한 확인에 사용)
public final class OpenedQuestions {
	private static final String NAME = "openedQuestions";
	
	private OpenedQuestions() {
	}
	
	public static void add(HttpSession session, int questionNo) {
		synchronized (session) {
			if (session.getAttribute(NAME) == null) {
				session.setAttribute(NAME, ConcurrentHashMap.newKeySet());
			}
		}
		@SuppressWarnings("unchecked")
		Set<Integer> opened = (Set<Integer>)session.getAttribute(NAME);
		opened.add(questionNo);
	}
	
	public static boolean contains(HttpSession session, int questionNo) {
		return session.getAttribute(NAME) instanceof Set<?> opened && opened.contains(questionNo);
	}
}
