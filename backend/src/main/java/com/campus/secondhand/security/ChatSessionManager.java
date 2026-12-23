package com.campus.secondhand.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 站内 IM 在线 WebSocket 会话注册与消息推送管理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatSessionManager {

    private final ObjectMapper objectMapper;

    private final Map<Long, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();

    public void register(Long userId, WebSocketSession session) {
        userSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
        log.debug("IM WebSocket 上线: userId={}, sessionId={}", userId, session.getId());
    }

    public void unregister(Long userId, WebSocketSession session) {
        if (userId == null) return;
        Set<WebSocketSession> set = userSessions.get(userId);
        if (set != null) {
            set.remove(session);
            if (set.isEmpty()) {
                userSessions.remove(userId);
            }
        }
        log.debug("IM WebSocket 下线: userId={}, sessionId={}", userId, session.getId());
    }

    public void pushToUser(Long userId, Object payload) {
        if (userId == null) return;
        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(payload);
            TextMessage textMessage = new TextMessage(json);
            for (WebSocketSession session : sessions) {
                if (session.isOpen()) {
                    synchronized (session) {
                        session.sendMessage(textMessage);
                    }
                }
            }
        } catch (IOException e) {
            log.warn("IM WebSocket 推送失败: userId={}, err={}", userId, e.getMessage());
        }
    }

    /**
     * 强制踢下线指定用户的所有在线 WebSocket 连接（管理员封号时调用）
     */
    public void kickUser(Long userId, String reason) {
        if (userId == null) return;
        Set<WebSocketSession> sessions = userSessions.remove(userId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        String finalReason = (reason != null && !reason.isBlank()) ? reason : "您的账号已被管理员封禁，已强制下线";
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "FORCE_LOGOUT");
        payload.put("reason", finalReason);
        String json = null;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (IOException e) {
            log.warn("序列化强制下线消息失败: userId={}, err={}", userId, e.getMessage());
        }

        for (WebSocketSession session : sessions) {
            try {
                if (session.isOpen()) {
                    synchronized (session) {
                        if (json != null) {
                            session.sendMessage(new TextMessage(json));
                        }
                        session.close(CloseStatus.POLICY_VIOLATION);
                    }
                }
            } catch (IOException e) {
                log.warn("关闭被封用户 WebSocket 会话异常: userId={}, sessionId={}, err={}",
                        userId, session.getId(), e.getMessage());
            }
        }
        log.info("已强制断开被封禁用户 WebSocket 会话: userId={}, closedCount={}", userId, sessions.size());
    }
}
