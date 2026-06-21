package com.emocare.ai.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 对象存储配置类
 * 所有配置通过环境变量注入，禁止硬编码
 */
@Data
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinIOConfig {

    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucket;
    private boolean secure = false;

    /**
     * 创建 MinioClient Bean
     */
    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }

    /**
     * 初始化默认桶（应用启动时自动创建）
     */
    @Bean
    public String initDefaultBucket(MinioClient minioClient) {
        try {
            if (bucket != null && !bucket.isEmpty()) {
                boolean exists = minioClient.bucketExists(
                        BucketExistsArgs.builder().bucket(bucket).build()
                );
                if (!exists) {
                    minioClient.makeBucket(
                            MakeBucketArgs.builder().bucket(bucket).build()
                    );
                    log.info("MinIO 存储桶 '{}' 创建成功", bucket);
                } else {
                    log.info("MinIO 存储桶 '{}' 已存在", bucket);
                }
            }
        } catch (Exception e) {
            log.warn("初始化 MinIO 存储桶 '{}' 失败: {}", bucket, e.getMessage());
        }
        return bucket;
    }
}
