package gd.fintech.lms.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

// 비밀번호 암호화와 확인 (BCrypt, 기존 DB의 PASSWORD() 형식은 확인만 지원)
@Component
public class PasswordHasher {
	// BCrypt가 처리할 수 있는 최대 길이 (byte)
	private static final int MAX_BYTES = 72;
	
	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
	// 없는 계정도 같은 시간이 걸리도록 비교에 사용하는 값
	private final String dummyHash = encoder.encode("lms");
	
	public String encode(String password) {
		if (!canEncode(password)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}
		return encoder.encode(password);
	}
	
	// 저장된 값이 없으면(없는 계정) 항상 false
	public boolean matches(String password, String storedHash) {
		if (password == null) {
			return false;
		}
		if (isLegacy(storedHash)) {
			return MessageDigest.isEqual(
					legacyHash(password).getBytes(StandardCharsets.US_ASCII), storedHash.getBytes(StandardCharsets.UTF_8));
		}
		boolean known = storedHash != null && !storedHash.isEmpty();
		return encoder.matches(password, known ? storedHash : dummyHash) && known;
	}
	
	// 로그인 성공시 새 방식으로 다시 저장해야 하는지 확인
	public boolean needsUpgrade(String password, String storedHash) {
		return isLegacy(storedHash) && canEncode(password);
	}
	
	private boolean canEncode(String password) {
		return password != null && !password.isEmpty() && password.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
	}
	
	private boolean isLegacy(String storedHash) {
		return storedHash != null && storedHash.length() == 41 && storedHash.charAt(0) == '*';
	}
	
	// MariaDB PASSWORD() 형식 : '*' + SHA1(SHA1(비밀번호))
	private String legacyHash(String password) {
		try {
			MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
			byte[] hash = sha1.digest(sha1.digest(password.getBytes(StandardCharsets.UTF_8)));
			return "*" + HexFormat.of().withUpperCase().formatHex(hash);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
