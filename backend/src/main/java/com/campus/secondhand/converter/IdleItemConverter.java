package com.campus.secondhand.converter;

import com.campus.secondhand.dto.IdleItemCreateDTO;
import com.campus.secondhand.dto.IdleItemUpdateDTO;
import com.campus.secondhand.entity.IdleItem;
import org.springframework.util.StringUtils;

import java.util.Date;

/**
 * 闲置商品 DTO 与实体转换器
 */
public final class IdleItemConverter {

    private IdleItemConverter() {
    }

    public static IdleItem toEntity(IdleItemCreateDTO dto, Long userId) {
        IdleItem item = new IdleItem();
        item.setUserId(userId);
        item.setIdleName(dto.getIdleName().trim());
        item.setIdleDetails(dto.getIdleDetails().trim());
        item.setPictureList(dto.getPictureList());
        item.setIdlePrice(dto.getIdlePrice());
        item.setIdlePlace(dto.getIdlePlace());
        item.setIdleLabel(dto.getIdleLabel());
        item.setItemCondition(StringUtils.hasText(dto.getItemCondition()) ? dto.getItemCondition() : "9成新");
        // 允许发布(1)或存草稿(3)
        byte targetStatus = (dto.getIdleStatus() != null && dto.getIdleStatus() == 3) ? (byte) 3 : (byte) 1;
        item.setIdleStatus(targetStatus);
        item.setReleaseTime(new Date());
        return item;
    }

    public static IdleItem toEntity(IdleItemUpdateDTO dto, Long userId) {
        IdleItem item = new IdleItem();
        item.setId(dto.getId());
        item.setUserId(userId);
        item.setIdleName(dto.getIdleName());
        item.setIdleDetails(dto.getIdleDetails());
        item.setPictureList(dto.getPictureList());
        item.setIdlePrice(dto.getIdlePrice());
        item.setIdlePlace(dto.getIdlePlace());
        item.setIdleLabel(dto.getIdleLabel());
        item.setItemCondition(dto.getItemCondition());
        item.setIdleStatus(dto.getIdleStatus());
        return item;
    }
}
