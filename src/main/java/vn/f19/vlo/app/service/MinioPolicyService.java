package vn.f19.vlo.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.f19.vlo.app.common.constant.Constant;
import vn.f19.vlo.fw.utils.FileUrlUtils;
import vn.f19.vlo.fw.utils.MinioUtils;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioPolicyService {
    private final MinioUtils minioUtils;
    @Value("${minio.bucketName}")
    private String bucketName;

    private final FileUrlUtils fileUrlUtils;

    public String addPolicyImage(MultipartFile image) {
        String originalFilename = image.getOriginalFilename();
        String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
        String filename = Constant.MINIO.POLICY + UUID.randomUUID() + extension;

        // Upload file to Minio
        minioUtils.uploadFile(bucketName, image, filename, image.getContentType());

        return fileUrlUtils.buildFileUrl(filename);
    }


}

