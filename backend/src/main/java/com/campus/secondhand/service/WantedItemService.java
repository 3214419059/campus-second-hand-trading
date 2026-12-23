package com.campus.secondhand.service;

import com.campus.secondhand.dto.WantedItemCreateDTO;
import com.campus.secondhand.dto.WantedItemQueryDTO;
import com.campus.secondhand.dto.WantedItemUpdateDTO;
import com.campus.secondhand.entity.WantedItem;
import com.campus.secondhand.vo.PageVo;

import java.util.List;

public interface WantedItemService {

    WantedItem createWantedItem(Long userId, WantedItemCreateDTO dto);

    PageVo<WantedItem> searchWantedItems(WantedItemQueryDTO queryDTO);

    List<WantedItem> getMyWantedItems(Long userId);

    WantedItem updateWantedItem(Long userId, WantedItemUpdateDTO dto);

    boolean deleteWantedItem(Long userId, Long id);
}
