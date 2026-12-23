package com.campus.secondhand.util;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.config.AliyunOssProperties;
import com.campus.secondhand.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.net.URI;

/**
 * 阿里云 OSS 客户端管理器：负责按需初始化连接、上传对象、删除对象及优雅关闭连接
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AliyunOssManager implements DisposableBean {

    private final AliyunOssProperties ossProperties;

    private volatile OSS ossClient;

    /**
     * 懒加载获取 OSS 客户端，避免未填密钥时导致 Spring 启动失败
     */
    private OSS getClient() {
        if (!ossProperties.isConfigured()) {
            throw new BusinessException(ErrorMsg.FILE_OSS_NOT_CONFIGURED);
        }
        if (ossClient == null) {
            synchronized (this) {
                if (ossClient == null) {
                    String endpoint = ossProperties.getEndpoint().trim();
                    if (!endpoint.startsWith("http://") && !endpoint.startsWith("https://")) {
                        endpoint = "https://" + endpoint;
                    }
                    ossClient = new OSSClientBuilder().build(
                            endpoint,
                            ossProperties.getAccessKeyId().trim(),
                            ossProperties.getAccessKeySecret().trim()
                    );
                    log.info("阿里云 OSS 客户端初始化成功: endpoint={}, bucket={}",
                            ossProperties.getCleanEndpointHost(), ossProperties.getBucketName());
                }
            }
        }
        return ossClient;
    }

    /**
     * 上传图片流到阿里云 OSS 并返回公网访问地址
     */
    public String upload(InputStream inputStream, String objectKey, String contentType, long contentLength) {
        OSS client = getClient();
        ObjectMetadata metadata = new ObjectMetadata();
        if (StringUtils.hasText(contentType)) {
            metadata.setContentType(contentType);
        }
        if (contentLength > 0) {
            metadata.setContentLength(contentLength);
        }
        // inline 确保浏览器直接渲染图片而非触发下载
        metadata.setContentDisposition("inline");

        PutObjectRequest request = new PutObjectRequest(
                ossProperties.getBucketName().trim(),
                objectKey,
                inputStream,
                metadata
        );
        try {
            client.putObject(request);
            String url = buildPublicUrl(objectKey);
            log.info("图片已上传至阿里云 OSS: key={}, url={}", objectKey, url);
            return url;
        } catch (OSSException e) {
            log.error("阿里云 OSS 服务端拒绝请求: code={}, message={}, requestId={}",
                    e.getErrorCode(), e.getErrorMessage(), e.getRequestId());
            throw new BusinessException(ErrorMsg.FILE_UPLOAD_ERROR,
                    "阿里云 OSS 上传失败[" + e.getErrorCode() + "]: " + e.getErrorMessage());
        } catch (ClientException e) {
            log.error("阿里云 OSS 客户端连接异常: code={}, message={}",
                    e.getErrorCode(), e.getErrorMessage());
            throw new BusinessException(ErrorMsg.FILE_UPLOAD_ERROR,
                    "阿里云 OSS 连接失败: " + e.getErrorMessage());
        }
    }

    /**
     * 根据完整公网 URL 删除 OSS 对象
     */
    public boolean deleteByUrl(String fileUrl) {
        if (!StringUtils.hasText(fileUrl) || !ossProperties.isConfigured()) {
            return false;
        }
        String objectKey = extractObjectKey(fileUrl);
        if (!StringUtils.hasText(objectKey)) {
            return false;
        }
        try {
            getClient().deleteObject(ossProperties.getBucketName().trim(), objectKey);
            log.info("已从阿里云 OSS 删除对象: key={}", objectKey);
            return true;
        } catch (Exception e) {
            log.warn("删除阿里云 OSS 对象失败: url={}, err={}", fileUrl, e.getMessage());
            return false;
        }
    }

    /**
     * 拼接对象公网访问 URL
     */
    public String buildPublicUrl(String objectKey) {
        String normalizedKey = objectKey.replaceFirst("^/+", "");
        if (StringUtils.hasText(ossProperties.getCustomDomain())) {
            String domain = ossProperties.getCustomDomain().trim().replaceAll("/+$", "");
            if (!domain.startsWith("http://") && !domain.startsWith("https://")) {
                domain = "https://" + domain;
            }
            return domain + "/" + normalizedKey;
        }
        return "https://" + ossProperties.getBucketName().trim()
                + "." + ossProperties.getCleanEndpointHost()
                + "/" + normalizedKey;
    }

    /**
     * 从公网 URL 中提取 OSS ObjectKey（校验域名归属当前 Bucket，防止误删外部链接）
     */
    public String extractObjectKey(String fileUrl) {
        if (!StringUtils.hasText(fileUrl)) {
            return null;
        }
        try {
            URI uri = URI.create(fileUrl.trim());
            String host = uri.getHost();
            if (!StringUtils.hasText(host)) {
                return null;
            }
            String expectedHost = ossProperties.getBucketName().trim() + "." + ossProperties.getCleanEndpointHost();
            String customHost = null;
            if (StringUtils.hasText(ossProperties.getCustomDomain())) {
                String domain = ossProperties.getCustomDomain().trim();
                if (!domain.startsWith("http://") && !domain.startsWith("https://")) {
                    domain = "https://" + domain;
                }
                customHost = URI.create(domain).getHost();
            }
            if (!host.equalsIgnoreCase(expectedHost) && (customHost == null || !host.equalsIgnoreCase(customHost))) {
                return null;
            }
            String path = uri.getPath();
            if (!StringUtils.hasText(path)) {
                return null;
            }
            return path.replaceFirst("^/+", "");
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public void destroy() {
        if (ossClient != null) {
            ossClient.shutdown();
            log.info("阿里云 OSS 客户端已关闭");
        }
    }
}
