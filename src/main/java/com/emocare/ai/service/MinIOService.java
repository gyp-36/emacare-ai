package com.emocare.ai.service;

import com.emocare.ai.config.MinIOConfig;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Bucket;
import io.minio.messages.Item;
import io.minio.messages.Part;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * MinIO 文件操作服务
 * 提供文件上传、下载、删除、桶管理等操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinIOService {

    private final MinioClient minioClient;
    private final MinIOConfig minIOConfig;

    // ==================== 基础操作 ====================

    /**
     * 上传文件
     *
     * @param objectName  对象名称（存储路径）
     * @param inputStream 文件输入流
     * @param size        文件大小
     * @param contentType 文件类型
     * @return 文件访问URL
     */
    public String uploadFile(String objectName, InputStream inputStream, long size, String contentType) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minIOConfig.getBucket())
                            .object(objectName)
                            .stream(inputStream, size, -1)
                            .contentType(contentType)
                            .build()
            );
            log.info("文件上传成功: {}", objectName);
            return getFileUrl(objectName);
        } catch (Exception e) {
            log.error("文件上传失败: {}", objectName, e);
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    /**
     * 上传文件（自动生成对象名）
     *
     * @param inputStream      文件输入流
     * @param size             文件大小
     * @param contentType      文件类型
     * @param originalFilename 原始文件名
     * @return 文件访问URL
     */
    public String uploadFile(InputStream inputStream, long size, String contentType, String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String objectName = generateObjectName(extension);
        return uploadFile(objectName, inputStream, size, contentType);
    }

    /**
     * 上传文件（按类型分子目录）
     *
     * @param inputStream      文件输入流
     * @param size             文件大小
     * @param contentType      文件类型
     * @param originalFilename 原始文件名
     * @param type             文件类型（image/voice/document）
     * @param userId           用户ID
     * @param conversationId   对话ID
     * @return 文件访问URL
     */
    public String uploadFile(InputStream inputStream, long size, String contentType,
                            String originalFilename, String type, Long userId, Long conversationId) {
        String extension = getExtension(originalFilename, contentType);
        String timestamp = java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String objectName = String.format("attachment/%s/%s-%s-%s%s", type, timestamp,
            userId != null ? userId : "0",
            conversationId != null ? conversationId : "0",
            extension);
        return uploadFile(objectName, inputStream, size, contentType);
    }

    /**
     * 根据文件名或 ContentType 获取文件扩展名
     */
    private String getExtension(String originalFilename, String contentType) {
        if (originalFilename != null && originalFilename.contains(".")) {
            return originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        if (contentType != null) {
            if (contentType.contains("jpeg") || contentType.contains("jpg")) return ".jpg";
            if (contentType.contains("png")) return ".png";
            if (contentType.contains("gif")) return ".gif";
            if (contentType.contains("webp")) return ".webp";
            if (contentType.contains("mp3")) return ".mp3";
            if (contentType.contains("wav")) return ".wav";
            if (contentType.contains("amr")) return ".amr";
            if (contentType.contains("ogg")) return ".ogg";
        }
        return "";
    }

    /**
     * 下载文件
     *
     * @param objectName 对象名称
     * @return 文件输入流
     */
    public InputStream downloadFile(String objectName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minIOConfig.getBucket())
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            log.error("文件下载失败: {}", objectName, e);
            throw new RuntimeException("文件下载失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取文件的Base64编码（带data URI前缀）
     *
     * @param objectName 对象名称
     * @return Base64编码字符串（格式：data:image/jpeg;base64,/9j/4AAQ...）
     */
    public String getFileAsBase64(String objectName) {
        try (InputStream inputStream = downloadFile(objectName)) {
            byte[] bytes = inputStream.readAllBytes();
            String base64 = Base64.getEncoder().encodeToString(bytes);
            String contentType = getObjectInfo(objectName).getContentType();
            if (contentType == null) {
                contentType = "image/jpeg";
            }
            return "data:" + contentType + ";base64," + base64;
        } catch (Exception e) {
            log.error("文件转换为Base64失败: {}", objectName, e);
            throw new RuntimeException("文件转换为Base64失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取文件的原始字节数据
     *
     * @param objectName 对象名称
     * @return 原始字节数组
     */
    public byte[] getFileAsBytes(String objectName) {
        try (InputStream inputStream = downloadFile(objectName)) {
            return inputStream.readAllBytes();
        } catch (Exception e) {
            log.error("文件读取失败: {}", objectName, e);
            throw new RuntimeException("文件读取失败: " + e.getMessage(), e);
        }
    }

    /**
     * 删除文件
     *
     * @param objectName 对象名称
     */
    public void deleteFile(String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minIOConfig.getBucket())
                            .object(objectName)
                            .build()
            );
            log.info("文件删除成功: {}", objectName);
        } catch (Exception e) {
            log.error("文件删除失败: {}", objectName, e);
            throw new RuntimeException("文件删除失败: " + e.getMessage(), e);
        }
    }

    /**
     * 判断文件是否存在
     *
     * @param objectName 对象名称
     * @return 是否存在
     */
    public boolean fileExists(String objectName) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(minIOConfig.getBucket())
                            .object(objectName)
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取文件访问URL
     *
     * @param objectName 对象名称
     * @return 文件访问URL
     */
    public String getFileUrl(String objectName) {
        return String.format("/%s/%s", minIOConfig.getBucket(), objectName);
    }

    /**
     * 获取预签名URL（带过期时间）
     *
     * @param objectName    对象名称
     * @param expirySeconds 过期秒数
     * @return 预签名URL
     */
    public String getPresignedUrl(String objectName, int expirySeconds) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minIOConfig.getBucket())
                            .object(objectName)
                            .expiry(expirySeconds, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            log.error("获取预签名URL失败: {}", objectName, e);
            throw new RuntimeException("获取预签名URL失败: " + e.getMessage(), e);
        }
    }

    // ==================== 批量操作 ====================

    /**
     * 批量上传文件
     *
     * @param files 文件信息列表
     * @return 上传成功的URL列表
     */
    public List<String> uploadFiles(List<FileUploadRequest> files) {
        List<String> urls = new ArrayList<>();
        for (FileUploadRequest file : files) {
            String url = uploadFile(file.getInputStream(), file.getSize(), file.getContentType(), file.getOriginalFilename());
            urls.add(url);
        }
        return urls;
    }

    /**
     * 批量删除文件
     *
     * @param objectNames 对象名称列表
     */
    public void deleteFiles(List<String> objectNames) {
        for (String objectName : objectNames) {
            deleteFile(objectName);
        }
    }

    // ==================== 桶管理操作 ====================

    /**
     * 创建桶（不存在时）
     *
     * @param bucketName 桶名称
     */
    public void createBucketIfNotExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucketName).build()
                );
                log.info("存储桶 '{}' 创建成功", bucketName);
            }
        } catch (Exception e) {
            log.error("创建存储桶失败: {}", bucketName, e);
            throw new RuntimeException("创建存储桶失败: " + e.getMessage(), e);
        }
    }

    /**
     * 判断桶是否存在
     *
     * @param bucketName 桶名称
     * @return 是否存在
     */
    public boolean bucketExists(String bucketName) {
        try {
            return minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );
        } catch (Exception e) {
            log.error("检查存储桶是否存在失败: {}", bucketName, e);
            return false;
        }
    }

    /**
     * 列出所有桶
     *
     * @return 桶列表
     */
    public List<Bucket> listBuckets() {
        try {
            return minioClient.listBuckets();
        } catch (Exception e) {
            log.error("列出存储桶失败", e);
            throw new RuntimeException("列出存储桶失败: " + e.getMessage(), e);
        }
    }

    /**
     * 列出桶内对象
     *
     * @param bucketName 桶名称（为空则使用默认桶）
     * @return 对象列表
     */
    public List<Item> listObjects(String bucketName) {
        try {
            String bucket = bucketName != null && !bucketName.isEmpty() ? bucketName : minIOConfig.getBucket();
            List<Item> items = new ArrayList<>();
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucket)
                            .build()
            );
            for (Result<Item> result : results) {
                items.add(result.get());
            }
            return items;
        } catch (Exception e) {
            log.error("列出对象失败", e);
            throw new RuntimeException("列出对象失败: " + e.getMessage(), e);
        }
    }

    // ==================== 元数据/统计查询 ====================

    /**
     * 获取对象信息
     *
     * @param objectName 对象名称
     * @return 对象信息
     */
    public ObjectInfo getObjectInfo(String objectName) {
        try {
            StatObjectResponse response = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(minIOConfig.getBucket())
                            .object(objectName)
                            .build()
            );
            return new ObjectInfo(
                    response.object(),
                    response.size(),
                    response.lastModified(),
                    response.contentType()
            );
        } catch (Exception e) {
            log.error("获取对象信息失败: {}", objectName, e);
            throw new RuntimeException("获取对象信息失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取存储统计信息
     *
     * @return 存储统计
     */
    public StorageStats getStorageStats() {
        try {
            List<Bucket> buckets = listBuckets();
            long totalSize = 0;
            long totalObjects = 0;

            for (Bucket bucket : buckets) {
                List<Item> objects = listObjects(bucket.name());
                totalObjects += objects.size();
                for (Item item : objects) {
                    totalSize += item.size();
                }
            }

            return new StorageStats(buckets.size(), totalObjects, totalSize);
        } catch (Exception e) {
            log.error("获取存储统计失败", e);
            throw new RuntimeException("获取存储统计失败: " + e.getMessage(), e);
        }
    }

    // ==================== 预签名操作 ====================

    /**
     * 获取预签名上传URL
     *
     * @param objectName    对象名称
     * @param expirySeconds 过期秒数
     * @return 预签名上传URL
     */
    public String getPresignedUploadUrl(String objectName, int expirySeconds) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(minIOConfig.getBucket())
                            .object(objectName)
                            .expiry(expirySeconds, TimeUnit.SECONDS)
                            .build()
            );
        } catch (Exception e) {
            log.error("获取预签名上传URL失败: {}", objectName, e);
            throw new RuntimeException("获取预签名上传URL失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取预签名下载URL
     *
     * @param objectName    对象名称
     * @param expirySeconds 过期秒数
     * @return 预签名下载URL
     */
    public String getPresignedDownloadUrl(String objectName, int expirySeconds) {
        return getPresignedUrl(objectName, expirySeconds);
    }

    // ==================== 工具方法 ====================

    /**
     * 生成唯一对象名
     *
     * @param extension 文件扩展名
     * @return 唯一对象名
     */
    private String generateObjectName(String extension) {
        return UUID.randomUUID().toString().replace("-", "") + extension;
    }

    // ==================== 内部类 ====================

    /**
     * 文件上传请求
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class FileUploadRequest {
        private InputStream inputStream;
        private long size;
        private String contentType;
        private String originalFilename;
    }

    /**
     * 对象信息
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class ObjectInfo {
        private String name;
        private long size;
        private java.time.ZonedDateTime lastModified;
        private String contentType;
    }

    /**
     * 存储统计
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class StorageStats {
        private int bucketCount;
        private long objectCount;
        private long totalSize;
    }
}
