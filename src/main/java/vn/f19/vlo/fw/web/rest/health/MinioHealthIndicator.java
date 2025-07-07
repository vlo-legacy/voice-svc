package vn.f19.vlo.fw.web.rest.health;

import io.minio.BucketExistsArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import vn.f19.vlo.fw.config.MinioConfig;

@Component
@RequiredArgsConstructor
public class MinioHealthIndicator implements HealthIndicator {

    private final MinioConfig minioConfig;

    @Override
    public Health health() {
        try {
            MinioClient minioClient = MinioClient.builder()
                    .endpoint(minioConfig.getUrl())
                    .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                    .build();

            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder()
                    .bucket(minioConfig.getBucketName()).build());

            return Health.up().withDetail("minio", exists ? "Connected" : "Bucket not found").build();

        } catch (Exception e) {
            return Health.down(e).withDetail("minio", "Connection failed").build();
        }
    }
}