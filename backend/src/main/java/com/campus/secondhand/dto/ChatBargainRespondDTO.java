package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 卖家响应站内 IM 议价请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatBargainRespondDTO {

    @NotNull(message = "议价消息ID不能为空")
    private Long messageId;

    @NotNull(message = "请指定是否同意议价")
    private Boolean accepted;

    private String replyNote;
}
