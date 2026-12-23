package com.campus.secondhand.service;

import com.campus.secondhand.entity.BrowseHistory;

import java.util.List;

/**
 * 浏览历史服务
 */
public interface BrowseHistoryService {

    void recordView(Long userId, Long idleId);

    List<BrowseHistory> getMyHistory(Long userId, int limit);

    boolean deleteOne(Long id, Long userId);

    void clearAll(Long userId);
}
