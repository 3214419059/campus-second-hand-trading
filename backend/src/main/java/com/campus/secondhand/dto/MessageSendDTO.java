package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发送留言请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageSendDTO {

    @NotNull(message = "商品ID不能为空")
    private Long idleId;

    @NotBlank(message = "留言内容不能为空")
    private String content;

    private Long toUser;

    private Long toMessage;
}
