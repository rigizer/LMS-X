package gd.fintech.lms.common;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

// 업로드 파일 저장과 삭제
@Component
public class FileStore {
	private static final Logger log = LoggerFactory.getLogger(FileStore.class);
	
	// 첨부파일로 올릴 수 있는 확장자
	private static final Set<String> ALLOWED = Set.of(
			// 문서
			"pdf", "hwp", "hwpx", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp", "rtf", "txt", "csv", "md",
			// 이미지
			"jpg", "jpeg", "png", "gif", "bmp", "webp",
			// 압축
			"zip", "7z", "rar", "alz", "egg", "tar", "gz", "tgz",
			// 영상, 음성
			"mp4", "avi", "mov", "mkv", "wmv", "mp3", "wav", "m4a",
			// 실습 소스
			"java", "py", "sql", "c", "cpp", "h", "cs", "kt", "ipynb");
	
	// 이미지 필드에 올릴 수 있는 형식 (실제 내용으로 확인한 형식 = 저장할 확장자)
	private static final Map<String, String> IMAGE_FORMATS = Map.of("jpeg", "jpg", "png", "png", "gif", "gif");
	
	// 저장 파일명 : UUID 32자리 + 확장자 (기존에 저장된 파일 포함)
	private static final Pattern FILE_NAME = Pattern.compile("[0-9a-f]{32}(\\.[^./\\\\\\p{Cntrl}]{1,20})?");
	
	public record StoredFile(String uuid, String original, long size, String type) {}
	
	@Autowired private PathUtil pathUtil;
	
	// 저장 파일명 형식 확인
	public static boolean isFileName(String fileName) {
		return fileName != null && FILE_NAME.matcher(fileName).matches();
	}
	
	// 파일을 선택하지 않은 입력칸
	public static boolean isEmpty(MultipartFile file) {
		return file == null || file.getOriginalFilename() == null || file.getOriginalFilename().isEmpty();
	}
	
	// 첨부파일 저장 (트랜잭션이 취소되면 파일도 삭제됨)
	public StoredFile save(String dirName, MultipartFile file) {
		String ext = extension(file.getOriginalFilename());
		if (!ALLOWED.contains(ext)) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "첨부할 수 없는 파일 형식입니다.");
		}
		return store(dirName, file, ext);
	}
	
	// 이미지 저장 (확장자가 아니라 파일 내용으로 확인)
	public StoredFile saveImage(String dirName, MultipartFile file) {
		String ext = IMAGE_FORMATS.get(imageFormat(file));
		if (ext == null) {
			throw new NoticeException(HttpStatus.BAD_REQUEST, "JPG, PNG, GIF 이미지만 등록할 수 있습니다.");
		}
		return store(dirName, file, ext);
	}
	
	// 파일 삭제 (트랜잭션이 정상적으로 끝난 뒤에 삭제됨)
	public void delete(String dirName, String fileName) {
		if (!isFileName(fileName)) {
			return;
		}
		File file = new File(pathUtil.PATH(dirName, null), fileName);
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			deleteFile(file);
			return;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				deleteFile(file);
			}
		});
	}
	
	private StoredFile store(String dirName, MultipartFile file, String ext) {
		String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
		File target = new File(pathUtil.PATH(dirName, null), fileName);
		
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCompletion(int status) {
					if (status != STATUS_COMMITTED) {
						deleteFile(target);
					}
				}
			});
		}
		try {
			file.transferTo(target);
		} catch (IOException e) {
			throw new IllegalStateException("파일을 저장할 수 없습니다.", e);
		}
		// 형식은 브라우저가 보낸 값이 아니라 확장자로 정함
		String type = MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM).toString();
		return new StoredFile(fileName, file.getOriginalFilename(), file.getSize(), type);
	}
	
	private void deleteFile(File file) {
		if (file.exists() && !file.delete()) {
			log.warn("파일을 삭제하지 못했습니다. {}", file.getName());
		}
	}
	
	// 확장자가 없으면 빈 문자열
	private static String extension(String fileName) {
		int point = fileName == null ? -1 : fileName.lastIndexOf('.');
		return point < 0 ? "" : fileName.substring(point + 1).toLowerCase(Locale.ROOT);
	}
	
	// 이미지로 읽을 수 없으면 빈 문자열
	private static String imageFormat(MultipartFile file) {
		try (InputStream in = file.getInputStream(); ImageInputStream image = new MemoryCacheImageInputStream(in)) {
			Iterator<ImageReader> readers = ImageIO.getImageReaders(image);
			if (!readers.hasNext()) {
				return "";
			}
			ImageReader reader = readers.next();
			try {
				reader.setInput(image, true, true);
				boolean readable = reader.getWidth(0) > 0 && reader.getHeight(0) > 0;
				return readable ? reader.getFormatName().toLowerCase(Locale.ROOT) : "";
			} finally {
				reader.dispose();
			}
		} catch (IOException | RuntimeException e) {
			return "";
		}
	}
}
