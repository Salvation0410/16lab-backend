package com.lab16.module.file.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.lab16.common.exception.BusinessException;
import com.lab16.config.OssProperties;
import com.lab16.module.file.service.FileService;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service implementation for file operations.
 */
@Service
public class FileServiceImpl implements FileService {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024L;

    private final OssProperties ossProperties;

    public FileServiceImpl(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
    }

    /**
     * Handles the upload flow.
     */
    @Override
    public String upload(MultipartFile file, String folder) {
        validateImage(file);
        String objectName = buildObjectName(file, folder);
        OSS ossClient = new OSSClientBuilder().build(
                normalizeEndpoint(ossProperties.getEndpoint()),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret());
        try (InputStream inputStream = file.getInputStream()) {
            // 文件统一上传至 OSS，数据库和前端只保存可访问的公开 URL。
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());
            ossClient.putObject(ossProperties.getBucket(), objectName, inputStream, metadata);
            return buildPublicUrl(objectName);
        } catch (IOException exception) {
            throw new BusinessException(500, "读取上传文件失败");
        } catch (Exception exception) {
            throw new BusinessException(500, "上传图片到OSS失败：" + exception.getMessage());
        } finally {
            ossClient.shutdown();
        }
    }

    /**
     * Validates image.
     */
    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new BusinessException("图片大小不能超过5MB");
        }
        String contentType = file.getContentType();
        if (!StringUtils.hasText(contentType)
                || !(contentType.equalsIgnoreCase("image/jpeg")
                || contentType.equalsIgnoreCase("image/png")
                || contentType.equalsIgnoreCase("image/webp")
                || contentType.equalsIgnoreCase("image/gif"))) {
            throw new BusinessException("仅支持 jpg、png、webp、gif 图片");
        }
    }

    /**
     * Builds object name.
     */
    private String buildObjectName(MultipartFile file, String folder) {
        String safeFolder = sanitizeFolder(folder);
        String extension = getExtension(file.getOriginalFilename(), file.getContentType());
        LocalDate now = LocalDate.now();
        return "%s/%d/%02d/%02d/%s%s".formatted(
                safeFolder,
                now.getYear(),
                now.getMonthValue(),
                now.getDayOfMonth(),
                UUID.randomUUID(),
                extension);
    }

    /**
     * Handles the sanitize folder flow.
     */
    private String sanitizeFolder(String folder) {
        if (!StringUtils.hasText(folder)) {
            return "common";
        }
        String safeFolder = folder.replace("\\", "/").replaceAll("[^a-zA-Z0-9/_-]", "");
        safeFolder = safeFolder.replaceAll("/+", "/");
        while (safeFolder.startsWith("/")) {
            safeFolder = safeFolder.substring(1);
        }
        while (safeFolder.endsWith("/")) {
            safeFolder = safeFolder.substring(0, safeFolder.length() - 1);
        }
        return StringUtils.hasText(safeFolder) ? safeFolder : "common";
    }

    /**
     * Returns extension.
     */
    private String getExtension(String originalFilename, String contentType) {
        if (StringUtils.hasText(originalFilename) && originalFilename.contains(".")) {
            String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            if (extension.matches("\\.(jpg|jpeg|png|webp|gif)")) {
                return extension;
            }
        }
        return switch (contentType.toLowerCase()) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
    }

    /**
     * Handles the normalize endpoint flow.
     */
    private String normalizeEndpoint(String endpoint) {
        if (!StringUtils.hasText(endpoint)) {
            throw new BusinessException("OSS endpoint 未配置");
        }
        return endpoint.startsWith("http://") || endpoint.startsWith("https://") ? endpoint : "https://" + endpoint;
    }

    /**
     * Builds public url.
     */
    private String buildPublicUrl(String objectName) {
        if (!StringUtils.hasText(ossProperties.getPublicBaseUrl())) {
            throw new BusinessException("OSS public-base-url 未配置");
        }
        String baseUrl = ossProperties.getPublicBaseUrl();
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + "/" + objectName;
    }
}
