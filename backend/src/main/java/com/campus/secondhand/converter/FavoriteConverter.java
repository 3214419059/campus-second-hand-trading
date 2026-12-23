package com.campus.secondhand.converter;

import com.campus.secondhand.dto.FavoriteAddDTO;
import com.campus.secondhand.entity.Favorite;

import java.util.Date;

/**
 * 收藏/购物车 DTO 与实体转换器
 */
public final class FavoriteConverter {

    private FavoriteConverter() {
    }

    public static Favorite toEntity(FavoriteAddDTO dto, Long userId) {
        Favorite favorite = new Favorite();
        favorite.setIdleId(dto.getIdleId());
        favorite.setUserId(userId);
        favorite.setCreateTime(new Date());
        return favorite;
    }
}
