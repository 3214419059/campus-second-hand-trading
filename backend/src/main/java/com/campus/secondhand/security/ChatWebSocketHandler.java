package com.campus.secondhand.security;

import com.campus.secondhand.dto.ChatSendDTO;
import com.campus.secondhand.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

/**
 * 站内 IM WebSocket 处理器：握手校验 JWT 与 Redis 黑名单，支持实时消息收发
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final String ATTR_USER_ID = "userId";
    private static final String ATTR_LOGIN_USER = "loginUser";

    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;
    private final ChatSessionManager chatSessionManager;
    private final ChatService chatService;
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = extractToken(session.getUri());
        LoginUser loginUser = jwtUtil.parseToken(token);
        if (loginUser == null || tokenBlacklistService.isBlacklisted(loginUser)) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        session.getAttributes().put(ATTR_USER_ID, loginUser.getId());
        session.getAttributes().put(ATTR_LOGIN_USER, loginUser);
        chatSessionManager.register(loginUser.getId(), session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long senderId = (Long) session.getAttributes().get(ATTR_USER_ID);
        LoginUser loginUser = (LoginUser) session.getAttributes().get(ATTR_LOGIN_USER);
        if (senderId == null || loginUser == null || tokenBlacklistService.isBlacklisted(loginUser)) {
            if (senderId != null && tokenBlacklistService.isUserBanned(senderId)) {
                String kickJson = objectMapper.writeValueAsString(
                        Map.of("type", "FORCE_LOGOUT", "reason", "您的账号已被管理员封禁，已强制下线"));
                session.sendMessage(new TextMessage(kickJson));
            }
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        String payload = message.getPayload();
        if ("PING".equalsIgnoreCase(payload.trim())) {
            session.sendMessage(new TextMessage("{\"type\":\"PONG\"}"));
            return;
        }
        try {
            ChatSendDTO dto = objectMapper.readValue(payload, ChatSendDTO.class);
            if (dto.getReceiverId() != null && StringUtils.hasText(dto.getContent())) {
                chatService.sendMessage(senderId, dto);
            }
        } catch (Exception e) {
            log.warn("WebSocket 消息处理失败: userId={}, err={}", senderId, e.getMessage());
            String errJson = objectMapper.writeValueAsString(Map.of("type", "ERROR", "msg", e.getMessage()));
            session.sendMessage(new TextMessage(errJson));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = (Long) session.getAttributes().get(ATTR_USER_ID);
        chatSessionManager.unregister(userId, session);
    }

    private String extractToken(URI uri) {
        if (uri == null) return null;
        return UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("token");
    }
}
