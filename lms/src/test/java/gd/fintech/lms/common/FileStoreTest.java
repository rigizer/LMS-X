package gd.fintech.lms.common;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStoreTest {
	@TempDir Path uploadDir;
	private final FileStore fileStore = new FileStore();
	
	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(fileStore, "pathUtil", new PathUtil(uploadDir.toString()));
	}
	
	private static MockMultipartFile file(String name, byte[] content) {
		return new MockMultipartFile("file", name, "text/html", content);
	}
	
	private static byte[] image(String format) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), format, out);
		return out.toByteArray();
	}
	
	@Test
	void 허용한_형식은_새_이름으로_저장하고_삭제() throws IOException {
		byte[] content = "내용".getBytes(StandardCharsets.UTF_8);
		FileStore.StoredFile stored = fileStore.save("archiveFile", file("보고서.최종.PDF", content));
		
		assertThat(FileStore.isFileName(stored.uuid())).isTrue();
		assertThat(stored.uuid()).endsWith(".pdf");
		assertThat(stored.original()).isEqualTo("보고서.최종.PDF");
		assertThat(stored.type()).isEqualTo("application/pdf");
		File saved = uploadDir.resolve("archiveFile").resolve(stored.uuid()).toFile();
		assertThat(Files.readAllBytes(saved.toPath())).isEqualTo(content);
		
		fileStore.delete("archiveFile", stored.uuid());
		assertThat(saved).doesNotExist();
	}
	
	@ParameterizedTest
	@ValueSource(strings = { "a.html", "a.svg", "a.jsp", "a.exe", "a.js", "a.pdf.html", "확장자없음", "a.", ".htaccess" })
	void 허용하지_않은_형식은_거부(String name) {
		assertThatThrownBy(() -> fileStore.save("archiveFile", file(name, new byte[] { 1 }))).isInstanceOf(NoticeException.class);
		assertThat(uploadDir.toFile().list()).isEmpty();
	}
	
	@Test
	void 이미지는_확장자가_아니라_내용으로_확인() throws IOException {
		assertThat(fileStore.saveImage("mypageImage", file("사진.html", image("png"))).uuid()).endsWith(".png");
		assertThat(fileStore.saveImage("mypageImage", file("사진", image("jpg"))).uuid()).endsWith(".jpg");
		assertThatThrownBy(() -> fileStore.saveImage("mypageImage", file("사진.png", "<html></html>".getBytes(StandardCharsets.UTF_8))))
				.isInstanceOf(NoticeException.class);
	}
	
	@ParameterizedTest
	@ValueSource(strings = { "../0123456789abcdef0123456789abcdef.png", "0123456789abcdef0123456789abcdef.a/b", "default.png", "a.png", "" })
	void 저장_파일명_형식이_아니면_거부(String name) {
		assertThat(FileStore.isFileName(name)).isFalse();
	}
}
