package com.campus.secondhand.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 站内即时聊天消息实体 sh_chat_message
 */
@Data
public class ChatMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long senderId;

    private Long receiverId;

    private Long idleId;

    private String content;

    /**
     * 消息类型（1文本、2图片、3校内自提约定）
     */
    private Byte msgType;

    /**
     * 是否已读（0未读、1已读）
     */
    private Byte isRead;

    private Date createTime;

    private User sender;

    private User receiver;

    private IdleItem idleItem;
}
