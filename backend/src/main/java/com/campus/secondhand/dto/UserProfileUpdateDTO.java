package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户公开资料修改请求 DTO（仅允许修改昵称与头像，禁止修改密码与封禁状态）
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfileUpdateDTO {

    @Size(max = 32, message = "昵称长度不能超过32位")
    private String nickname;

    @Size(max = 256, message = "头像地址长度不能超过256位")
    private String avatar;
}
