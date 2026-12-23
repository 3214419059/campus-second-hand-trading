package com.campus.secondhand.service.impl;

import com.campus.secondhand.entity.BrowseHistory;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.mapper.BrowseHistoryMapper;
import com.campus.secondhand.mapper.IdleItemMapper;
import com.campus.secondhand.service.BrowseHistoryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BrowseHistoryServiceImpl implements BrowseHistoryService {

    @Resource
    private BrowseHistoryMapper browseHistoryMapper;

    @Resource
    private IdleItemMapper idleItemMapper;

    @Override
    public void recordView(Long userId, Long idleId) {
        if (userId == null || idleId == null) {
            return;
        }
        browseHistoryMapper.upsertHistory(userId, idleId, new Date());
    }

    @Override
    public List<BrowseHistory> getMyHistory(Long userId, int limit) {
        List<BrowseHistory> list = browseHistoryMapper.selectByUserId(userId, Math.max(1, Math.min(limit, 50)));
        if (list.isEmpty()) {
            return list;
        }
        List<Long> idleIds = new ArrayList<>();
        for (BrowseHistory h : list) {
            idleIds.add(h.getIdleId());
        }
        List<IdleItem> items = idleItemMapper.findIdleByList(idleIds);
        Map<Long, IdleItem> map = new HashMap<>();
        for (IdleItem item : items) {
            map.put(item.getId(), item);
        }
        List<BrowseHistory> result = new ArrayList<>();
        for (BrowseHistory h : list) {
            IdleItem item = map.get(h.getIdleId());
            if (item != null && item.getIdleStatus() != null && item.getIdleStatus() != 0) {
                h.setIdleItem(item);
                result.add(h);
            }
        }
        return result;
    }

    @Override
    public boolean deleteOne(Long id, Long userId) {
        return browseHistoryMapper.deleteByIdAndUser(id, userId) == 1;
    }

    @Override
    public void clearAll(Long userId) {
        browseHistoryMapper.clearByUserId(userId);
    }
}
