package gd.fintech.lms.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

// 비밀글 비밀번호 암호화와 확인 (빈 값은 비밀글이 아님)
@Component
@RequiredArgsConstructor
public class QuestionPassword {
	private static final Pattern HASH = Pattern.compile("\\$2[aby]\\$[0-9]{2}\\$[./0-9A-Za-z]{53}");
	
	private final PasswordHasher passwordHasher;
	
	public String encode(String password) {
		return password == null || password.isEmpty() ? "" : passwordHasher.encode(digest(password));
	}
	
	public boolean matches(String password, String saved) {
		if (password == null || saved == null || saved.isEmpty()) {
			return false;
		}
		// 아직 전환되지 않은 기존 데이터
		if (!isEncoded(saved)) {
			return MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8), saved.getBytes(StandardCharsets.UTF_8));
		}
		return passwordHasher.matches(digest(password), saved);
	}
	
	public boolean isEncoded(String saved) {
		return HASH.matcher(saved).matches();
	}
	
	// 기존에 저장된 긴 비밀번호도 BCrypt의 길이 제한 없이 처리
	private String digest(String password) {
		try {
			return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
