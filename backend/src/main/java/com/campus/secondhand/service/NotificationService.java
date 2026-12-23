package com.campus.secondhand.service;

import com.campus.secondhand.entity.Notification;
import com.campus.secondhand.vo.UnreadSummaryVo;

import java.util.List;

public interface NotificationService {

    Notification notify(Long userId, String type, String title, String content, Long relatedId, String relatedUrl);

    List<Notification> getMyNotifications(Long userId, String type, int limit);

    UnreadSummaryVo getUnreadSummary(Long userId);

    boolean markRead(Long userId, Long id);

    int markAllRead(Long userId, String type);
}
