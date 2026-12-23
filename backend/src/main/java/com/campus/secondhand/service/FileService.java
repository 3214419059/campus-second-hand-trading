package com.campus.secondhand.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件与图片存储服务
 */
public interface FileService {

    /**
     * 校验并上传图片（优先上传至阿里云 OSS，返回可直接访问的完整 URL）
     */
    String uploadImage(MultipartFile multipartFile) throws IOException;

    /**
     * 删除已上传的图片（支持 OSS 公网 URL 与历史本地图片 URL）
     */
    boolean deleteImage(String fileUrl);
}
