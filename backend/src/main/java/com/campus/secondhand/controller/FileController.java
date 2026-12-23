package com.campus.secondhand.controller;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.service.FileService;
import com.campus.secondhand.vo.ResultVo;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

/**
 * 图片上传与访问接口（新上传走阿里云 OSS，保留 /image 兼容历史本地测试图）
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @Value("${userFilePath:xmtp}")
    private String userFilePath;

    /**
     * 上传图片至阿里云 OSS，返回可直接访问的公网 URL
     */
    @PostMapping({"/file", "/file/"})
    public ResultVo<?> uploadFile(@RequestParam("file") MultipartFile multipartFile) {
        try {
            String imageUrl = fileService.uploadImage(multipartFile);
            return ResultVo.success(imageUrl);
        } catch (IOException e) {
            log.error("图片上传发生 IO 异常", e);
            return ResultVo.fail(ErrorMsg.FILE_UPLOAD_ERROR);
        }
    }

    /**
     * 删除已上传图片（支持 OSS URL）
     */
    @DeleteMapping({"/file", "/file/"})
    public ResultVo<?> deleteFile(@RequestParam("url") String url) {
        if (fileService.deleteImage(url)) {
            return ResultVo.success();
        }
        return ResultVo.fail(ErrorMsg.FILE_NOT_EXIT);
    }

    /**
     * 历史本地图片访问接口（仅用于兼容旧数据库测试数据，已增加路径穿越防护）
     */
    @GetMapping("/image")
    public void getImage(@RequestParam("imageName") String imageName,
                         HttpServletResponse response) throws IOException {
        if (!StringUtils.hasText(imageName)
                || imageName.contains("..")
                || imageName.contains("/")
                || imageName.contains("\\")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        File fileDir = new File(userFilePath);
        File image = new File(fileDir.getAbsolutePath(), imageName);
        if (!image.exists() || !image.isFile()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String contentType = Files.probeContentType(image.toPath());
        response.setContentType(StringUtils.hasText(contentType) ? contentType : MediaType.APPLICATION_OCTET_STREAM_VALUE);
        try (InputStream in = new FileInputStream(image)) {
            in.transferTo(response.getOutputStream());
        }
    }
}
