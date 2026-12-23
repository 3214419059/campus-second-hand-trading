package com.campus.secondhand.service.impl;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.config.AliyunOssProperties;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.service.FileService;
import com.campus.secondhand.util.AliyunOssManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 图片上传与删除服务实现：支持阿里云 OSS 主存储与本地目录回退模式
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private static final DateTimeFormatter DATE_DIR_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "webp"
    );

    private static final Map<String, String> EXTENSION_CONTENT_TYPES = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "gif", "image/gif",
            "webp", "image/webp"
    );

    private final AliyunOssProperties ossProperties;
    private final AliyunOssManager aliyunOssManager;

    @Value("${userFilePath:xmtp}")
    private String userFilePath;

    @Value("${baseUrl:http://localhost:8080}")
    private String baseUrl;

    @Override
    public String uploadImage(MultipartFile multipartFile) throws IOException {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new BusinessException(ErrorMsg.FILE_UPLOAD_ERROR, "上传文件不能为空");
        }

        long maxBytes = ossProperties.getMaxImageSizeMb() * 1024L * 1024L;
        if (multipartFile.getSize() > maxBytes) {
            throw new BusinessException(ErrorMsg.FILE_SIZE_ERROR,
                    "图片大小不能超过 " + ossProperties.getMaxImageSizeMb() + "MB");
        }

        String extension = extractAndValidateExtension(multipartFile.getOriginalFilename(), multipartFile.getContentType());
        String contentType = EXTENSION_CONTENT_TYPES.getOrDefault(extension, "application/octet-stream");
        String uuidName = UUID.randomUUID().toString().replace("-", "") + "." + extension;

        if (ossProperties.isEnabled()) {
            String objectKey = buildObjectKey(uuidName);
            try (InputStream inputStream = multipartFile.getInputStream()) {
                return aliyunOssManager.upload(inputStream, objectKey, contentType, multipartFile.getSize());
            }
        }

        // 关闭 OSS 时回退到本地目录存储
        return saveToLocal(multipartFile, uuidName);
    }

    @Override
    public boolean deleteImage(String fileUrl) {
        if (!StringUtils.hasText(fileUrl)) {
            return false;
        }
        if (ossProperties.isEnabled() && aliyunOssManager.extractObjectKey(fileUrl) != null) {
            return aliyunOssManager.deleteByUrl(fileUrl);
        }
        // 兼容历史本地 /image?imageName=xxx 删除
        int idx = fileUrl.indexOf("imageName=");
        if (idx >= 0) {
            String imageName = fileUrl.substring(idx + "imageName=".length());
            int ampIdx = imageName.indexOf('&');
            if (ampIdx >= 0) {
                imageName = imageName.substring(0, ampIdx);
            }
            if (!imageName.contains("..") && !imageName.contains("/") && !imageName.contains("\\")) {
                File target = new File(new File(userFilePath).getAbsolutePath(), imageName);
                return target.exists() && target.delete();
            }
        }
        return false;
    }

    private String buildObjectKey(String fileName) {
        String datePath = LocalDate.now().format(DATE_DIR_FORMATTER);
        String prefix = StringUtils.hasText(ossProperties.getDirPrefix())
                ? ossProperties.getDirPrefix().trim().replaceAll("^/+|/+$", "")
                : "campus-secondhand";
        return prefix + "/" + datePath + "/" + fileName;
    }

    private String saveToLocal(MultipartFile multipartFile, String fileName) throws IOException {
        File fileDir = new File(userFilePath);
        if (!fileDir.exists() && !fileDir.mkdirs()) {
            throw new BusinessException(ErrorMsg.FILE_UPLOAD_ERROR);
        }
        File targetFile = new File(fileDir.getAbsolutePath(), fileName);
        multipartFile.transferTo(targetFile);
        return baseUrl.replaceAll("/+$", "") + "/image?imageName=" + fileName;
    }

    private String extractAndValidateExtension(String originalFilename, String contentType) {
        String ext = "";
        if (StringUtils.hasText(originalFilename)) {
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex >= 0 && dotIndex < originalFilename.length() - 1) {
                ext = originalFilename.substring(dotIndex + 1).toLowerCase();
            }
        }
        if (!StringUtils.hasText(ext) && StringUtils.hasText(contentType)) {
            ext = switch (contentType.toLowerCase()) {
                case "image/jpeg" -> "jpg";
                case "image/png" -> "png";
                case "image/gif" -> "gif";
                case "image/webp" -> "webp";
                default -> "";
            };
        }
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException(ErrorMsg.FILE_TYPE_ERROR);
        }
        return ext;
    }
}
