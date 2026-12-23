package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 提交校园实名认证申请 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CampusVerifySubmitDTO {

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "学号/工号不能为空")
    private String studentNo;

    @NotBlank(message = "所属院系不能为空")
    private String college;

    @NotBlank(message = "请上传校园卡或学生证照片")
    private String campusCardUrl;
}
