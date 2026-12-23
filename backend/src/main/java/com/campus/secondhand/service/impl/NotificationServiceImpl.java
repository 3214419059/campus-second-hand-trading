package com.campus.secondhand.service.impl;

import com.campus.secondhand.entity.Notification;
import com.campus.secondhand.mapper.ChatMessageMapper;
import com.campus.secondhand.mapper.NotificationMapper;
import com.campus.secondhand.security.ChatSessionManager;
import com.campus.secondhand.service.NotificationService;
import com.campus.secondhand.vo.UnreadSummaryVo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Resource
    private NotificationMapper notificationMapper;

    @Resource
    private ChatMessageMapper chatMessageMapper;

    @Resource
    private ChatSessionManager chatSessionManager;

    @Override
    public Notification notify(Long userId, String type, String title, String content, Long relatedId, String relatedUrl) {
        if (userId == null) {
            return null;
        }
        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type != null ? type : Notification.TYPE_SYSTEM);
        n.setTitle(title != null ? title : "系统提醒");
        n.setContent(content != null ? content : "");
        n.setRelatedId(relatedId);
        n.setRelatedUrl(relatedUrl);
        n.setIsRead((byte) 0);
        n.setCreateTime(new Date());
        notificationMapper.insert(n);

        // 实时通过 WebSocket 推送给在线用户（新咨询 / 新订单 / 新评价）
        chatSessionManager.pushToUser(userId, Map.of("type", "NOTIFICATION", "data", n));
        return n;
    }

    @Override
    public List<Notification> getMyNotifications(Long userId, String type, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return notificationMapper.selectByUser(userId, type, safeLimit);
    }

    @Override
    public UnreadSummaryVo getUnreadSummary(Long userId) {
        int chatUnread = chatMessageMapper.countUnread(userId);
        int consultUnread = 0;
        int orderUnread = 0;
        int reviewUnread = 0;
        int systemUnread = 0;

        List<Map<String, Object>> grouped = notificationMapper.countUnreadGrouped(userId);
        for (Map<String, Object> row : grouped) {
            String type = String.valueOf(row.get("type"));
            Number cntNum = (Number) row.get("cnt");
            int cnt = cntNum != null ? cntNum.intValue() : 0;
            switch (type) {
                case Notification.TYPE_CONSULT -> consultUnread += cnt;
                case Notification.TYPE_ORDER -> orderUnread += cnt;
                case Notification.TYPE_REVIEW -> reviewUnread += cnt;
                default -> systemUnread += cnt;
            }
        }
        int notificationUnread = consultUnread + orderUnread + reviewUnread + systemUnread;
        return UnreadSummaryVo.builder()
                .chatUnread(chatUnread)
                .consultUnread(consultUnread)
                .orderUnread(orderUnread)
                .reviewUnread(reviewUnread)
                .systemUnread(systemUnread)
                .notificationUnread(notificationUnread)
                .totalUnread(chatUnread + notificationUnread)
                .build();
    }

    @Override
    public boolean markRead(Long userId, Long id) {
        return notificationMapper.markRead(id, userId) >= 0;
    }

    @Override
    public int markAllRead(Long userId, String type) {
        return notificationMapper.markAllRead(userId, type);
    }
}
