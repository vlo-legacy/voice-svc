package vn.f19.vlo.app.controller.v1;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.f19.vlo.app.client.minio.MinioService;
import vn.f19.vlo.app.service.MinioPolicyService;
import vn.f19.vlo.app.service.ProfileService;
import vn.f19.vlo.fw.web.rest.base.BaseResponse;

@Slf4j
@RestController
@RequestMapping("/v1/file")
@RequiredArgsConstructor
@CrossOrigin("*")
public class MinioController {
    private final MinioService minioService;
    private final ProfileService profileService;
    private final MinioPolicyService minioPolicyService;

    @GetMapping()
    public ResponseEntity<InputStreamResource> getFile(@RequestParam String filePath) throws Exception {
        return minioService.getFile(filePath);
    }

    @PostMapping(value ="/avatar", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    @Operation(summary = "Cập nhật ảnh đại diện", description = "Cập nhật ảnh đại diện")
    public BaseResponse<String> uploadAvatar(@RequestParam(value = "image", required = false) MultipartFile image) {
        log.info("request update avatar");
        return BaseResponse.ok(profileService.uploadAvatar(image));
    }

    @PostMapping(value ="/policy", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    @Operation(summary = "Thêm ảnh chính sách", description = "Thêm ảnh chính sách")
    public BaseResponse<String> addPolicyImage(@RequestParam(value = "image", required = false) MultipartFile image) {
        log.info("request add policy image");
        return BaseResponse.ok(minioPolicyService.addPolicyImage(image));
    }

    @DeleteMapping()
    @Operation(summary = "Xóa ảnh", description = "Xóa ảnh")
    public BaseResponse<Void> deleteFile(@RequestParam String filePath) throws Exception {
        log.info("delete file: {}", filePath);
        minioService.deleteFile(filePath);
        return BaseResponse.ok();
    }
}
