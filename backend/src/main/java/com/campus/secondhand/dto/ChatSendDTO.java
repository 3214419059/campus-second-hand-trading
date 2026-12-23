package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 站内 IM 聊天消息发送 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatSendDTO {

    @NotNull(message = "接收方用户ID不能为空")
    private Long receiverId;

    private Long idleId;

    @NotBlank(message = "消息内容不能为空")
    private String content;

    /**
     * 1 文本、2 图片、3 校内自提约定
     */
    private Byte msgType = 1;
}
