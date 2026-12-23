package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 图像识别辅助分类请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImageClassifyDTO {

    @NotBlank(message = "请先上传图片")
    private String imageUrl;

    private String hintText;
}
