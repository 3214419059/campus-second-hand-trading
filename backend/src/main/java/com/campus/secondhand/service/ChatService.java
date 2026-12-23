package com.campus.secondhand.service;

import com.campus.secondhand.dto.ChatBargainRespondDTO;
import com.campus.secondhand.dto.ChatSendDTO;
import com.campus.secondhand.entity.ChatMessage;
import com.campus.secondhand.vo.ChatSessionVo;

import java.util.List;

/**
 * 站内即时聊天 IM 服务（含议价与自提约定）
 */
public interface ChatService {

    ChatMessage sendMessage(Long senderId, ChatSendDTO dto);

    ChatMessage respondBargain(Long operatorId, ChatBargainRespondDTO dto);

    List<ChatSessionVo> getSessions(Long userId);

    List<ChatMessage> getConversation(Long userId, Long peerId);

    int getUnreadCount(Long userId);
}
