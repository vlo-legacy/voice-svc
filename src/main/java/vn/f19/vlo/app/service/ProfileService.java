package vn.f19.vlo.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.f19.vlo.app.common.constant.Constant;
import vn.f19.vlo.app.domain.entity.Profile;
import vn.f19.vlo.app.repository.ProfileRepository;
import vn.f19.vlo.fw.utils.FileUrlUtils;
import vn.f19.vlo.fw.utils.MinioUtils;
import vn.f19.vlo.fw.utils.SecurityUtils;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final MinioUtils minioUtils;
    @Value("${minio.bucketName}")
    private String bucketName;

    private final FileUrlUtils fileUrlUtils;

    @Transactional
    public String uploadAvatar(MultipartFile image) {
        if (ObjectUtils.isEmpty(image)) {
            throw new RuntimeException("Hình ảnh trống");
        }

        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Profile profile = handleUpdateAvatar(image, currentUserId);

        try {
            profile = profileRepository.save(profile);
        } catch (Exception e) {
            log.error("Lỗi khi lưu hình ảnh: {}", e.getMessage());
        }

        return fileUrlUtils.buildFileUrl(profile.getAvatarUrl());
    }

    private Profile handleUpdateAvatar(MultipartFile image, UUID userId) {
        try {
            Profile profile = profileRepository.findByUserId(userId)
                    .orElseThrow(() -> new RuntimeException("Không tìm profile: " + userId));

            if (ObjectUtils.isNotEmpty(profile.getAvatarUrl())) {
                try {
                    minioUtils.removeFile(bucketName, profile.getAvatarUrl());
                } catch (Exception e) {
                    log.error("Lỗi khi xóa ảnh cũ: {}", e.getMessage());
                }
            }

            // Generate unique filename
            String originalFilename = image.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = Constant.MINIO.AVATAR + UUID.randomUUID() + extension;

            // Upload file to Minio
            minioUtils.uploadFile(bucketName, image, filename, image.getContentType());

            profile.setAvatarUrl(filename);
            return profile;
        } catch (Exception e) {
            log.error("Error uploading avatar image: ", e);
            throw new RuntimeException("Không thể tải lên hình ảnh: " + e.getMessage());
        }
    }
}
