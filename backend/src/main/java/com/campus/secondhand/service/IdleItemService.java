package com.campus.secondhand.service;

import com.campus.secondhand.dto.IdleItemQueryDTO;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.vo.PageVo;

import java.util.List;
import java.util.Map;

public interface IdleItemService {

    boolean addIdleItem(IdleItem idleItemModel);

    IdleItem getIdleItem(Long id);

    List<IdleItem> getAllIdelItem(Long userId);

    PageVo<IdleItem> findIdleItem(String findValue, int page, int nums);

    PageVo<IdleItem> searchIdleItems(IdleItemQueryDTO queryDTO);

    PageVo<IdleItem> findIdleItem1(String findValue, int status, int page, int nums);

    PageVo<IdleItem> findIdleItemByLable(int idleLabel, int page, int nums);

    boolean updateIdleItem(IdleItem idleItemModel);

    PageVo<IdleItem> adminGetIdleList(int status, int page, int nums);

    List<Map<String, Object>> getCategoryStatistics();
}
