package gd.fintech.lms;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import gd.fintech.lms.common.QuestionPassword;
import gd.fintech.lms.student.mapper.StudentQnaMapper;
import gd.fintech.lms.vo.Question;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// 기존 비밀글 비밀번호를 암호화된 값으로 변경 (앱을 시작할 때 남은 데이터만 처리)
@Slf4j
@Component
@RequiredArgsConstructor
public class QuestionPasswordUpgrade {
	// 이전 화면에서 비밀번호가 없는 글을 뜻하던 값
	private static final String NO_PASSWORD = "0";
	
	private final StudentQnaMapper studentQnaMapper;
	private final QuestionPassword questionPassword;
	
	// 글이 많아도 접속이 늦어지지 않도록 따로 실행 (끝나기 전에도 기존 비밀번호로 열람 가능)
	@EventListener(ApplicationReadyEvent.class)
	public void start() {
		Thread.ofVirtual().name("question-password-upgrade").start(this::upgrade);
	}
	
	private void upgrade() {
		try {
			int count = 0;
			for (Question question : studentQnaMapper.selectQnaPasswordList()) {
				String saved = question.getQuestionPassword();
				if (!questionPassword.isEncoded(saved)) {
					String encoded = saved.equals(NO_PASSWORD) ? "" : questionPassword.encode(saved);
					count += studentQnaMapper.updateQnaPasswordHash(question.getQuestionNo(), saved, encoded);
				}
			}
			if (count > 0) {
				log.info("비밀글 비밀번호 {}건 전환", count);
			}
		} catch (DataAccessException e) {
			log.warn("비밀글 비밀번호 전환 실패, docker/db/migration 적용 여부 확인 필요 [{}]", e.getClass().getSimpleName());
		}
	}
}
