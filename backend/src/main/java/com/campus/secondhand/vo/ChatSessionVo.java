package com.campus.secondhand.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 站内 IM 会话列表项 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatSessionVo {

    private Long peerId;

    private String peerNickname;

    private String peerAvatar;

    private Byte peerAuthStatus;

    private Long lastIdleId;

    private String lastIdleName;

    private String lastIdleImg;

    private String lastContent;

    private Date lastTime;

    private Integer unreadCount;
}
