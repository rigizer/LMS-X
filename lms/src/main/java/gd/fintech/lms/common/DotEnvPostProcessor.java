package gd.fintech.lms.common;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;

// 로컬 실행시 작업 폴더 또는 상위 폴더의 .env를 읽음 (실제 환경변수가 우선함)
public class DotEnvPostProcessor implements EnvironmentPostProcessor {

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		for (String name : new String[] { ".env", "../.env" }) {
			Path path = Paths.get(name);
			if (!Files.isRegularFile(path)) {
				continue;
			}
			
			Properties properties = new Properties();
			try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
				properties.load(reader);
			} catch (IOException e) {
				throw new IllegalStateException(".env 파일을 읽을 수 없습니다.", e);
			}
			// 값이 빈 항목은 application.properties의 기본값을 사용
			properties.values().removeIf(value -> value.toString().trim().isEmpty());
			environment.getPropertySources().addLast(new PropertiesPropertySource("dotenv", properties));
			return;
		}
	}
}
