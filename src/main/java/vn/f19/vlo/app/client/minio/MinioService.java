package vn.f19.vlo.app.client.minio;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import vn.f19.vlo.fw.utils.MinioUtils;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class MinioService {

	private final MinioUtils minioUtils;

	@Value("${minio.bucketName}")
	private String bucketName;

	public ResponseEntity<InputStreamResource> getFile(String filePath) throws Exception {
		if (!minioUtils.isObjectExist(bucketName, filePath)) {
			return ResponseEntity.notFound().build();
		}

		InputStream fileStream = minioUtils.getObject(bucketName, filePath);

		String contentType = determineContentType(filePath);

		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + getFileName(filePath) + "\"");

		return ResponseEntity.ok().headers(headers).contentType(MediaType.parseMediaType(contentType))
				.body(new InputStreamResource(fileStream));
	}

	public void deleteFile(String filePath) throws Exception {
		if (ObjectUtils.isNotEmpty(filePath)) {
			try {
				minioUtils.removeFile(bucketName, filePath);
			} catch (Exception e) {
				throw new RuntimeException("Xóa file không thành công: " + e.getMessage());
			}
		}
	}

	private String getFileName(String filePath) {
		int lastSlashIndex = filePath.lastIndexOf('/');

		if (lastSlashIndex == -1) {
			return filePath;
		}
		return filePath.substring(lastSlashIndex + 1);
	}

	private String determineContentType(String filePath) {
		String fileName = filePath.toLowerCase();

		if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
			return "image/jpeg";
		} else if (fileName.endsWith(".png")) {
			return "image/png";
		} else if (fileName.endsWith(".gif")) {
			return "image/gif";
		} else if (fileName.endsWith(".pdf")) {
			return "application/pdf";
		} else if (fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
			return "application/msword";
		} else if (fileName.endsWith(".xls") || fileName.endsWith(".xlsx")) {
			return "application/vnd.ms-excel";
		} else if (fileName.endsWith(".txt")) {
			return "text/plain";
		} else {
			return "application/octet-stream";
		}
	}
}