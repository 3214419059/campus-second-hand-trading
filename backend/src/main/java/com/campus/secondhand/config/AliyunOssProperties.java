package com.campus.secondhand.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 阿里云 OSS 对象存储配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "aliyun.oss")
public class AliyunOssProperties {

    /**
     * 是否启用阿里云 OSS（关闭时回退到本地目录存储）
     */
    private boolean enabled = true;

    /**
     * OSS Endpoint（如 oss-cn-hangzhou.aliyuncs.com 或 https://oss-cn-hangzhou.aliyuncs.com）
     */
    private String endpoint;

    /**
     * 阿里云 AccessKey ID
     */
    private String accessKeyId;

    /**
     * 阿里云 AccessKey Secret
     */
    private String accessKeySecret;

    /**
     * Bucket 名称
     */
    private String bucketName;

    /**
     * 对象存储目录前缀（按日期分目录：dirPrefix/yyyy/MM/dd/uuid.ext）
     */
    private String dirPrefix = "campus-secondhand";

    /**
     * 可选自定义加速域名（如 https://img.example.com），留空则自动拼接默认公网域名
     */
    private String customDomain;

    /**
     * 单张图片最大允许大小（MB）
     */
    private long maxImageSizeMb = 10L;

    public boolean isConfigured() {
        return StringUtils.hasText(endpoint)
                && StringUtils.hasText(accessKeyId)
                && StringUtils.hasText(accessKeySecret)
                && StringUtils.hasText(bucketName);
    }

    /**
     * 返回去除协议头和尾部斜杠后的干净 Endpoint 主机名
     */
    public String getCleanEndpointHost() {
        if (!StringUtils.hasText(endpoint)) {
            return "";
        }
        return endpoint.trim()
                .replaceFirst("^https?://", "")
                .replaceAll("/+$", "");
    }
}
