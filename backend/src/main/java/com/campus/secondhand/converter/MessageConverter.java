package com.campus.secondhand.converter;

import com.campus.secondhand.dto.MessageSendDTO;
import com.campus.secondhand.entity.Message;

import java.util.Date;

/**
 * 留言 DTO 与实体转换器
 */
public final class MessageConverter {

    private MessageConverter() {
    }

    public static Message toEntity(MessageSendDTO dto, Long userId) {
        Message message = new Message();
        message.setIdleId(dto.getIdleId());
        message.setContent(dto.getContent());
        message.setToUser(dto.getToUser());
        message.setToMessage(dto.getToMessage());
        message.setUserId(userId);
        message.setCreateTime(new Date());
        return message;
    }
}
