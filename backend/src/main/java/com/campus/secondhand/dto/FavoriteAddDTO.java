package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 加入收藏/购物车请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FavoriteAddDTO {

    @NotNull(message = "商品ID不能为空")
    private Long idleId;
}
