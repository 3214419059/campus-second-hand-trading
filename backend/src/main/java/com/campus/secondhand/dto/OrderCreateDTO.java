package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建订单请求 DTO（支持校内当面交易 / 在线模拟支付、约定自提时间与议价备注）
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderCreateDTO {

    @NotNull(message = "商品ID不能为空")
    private Long idleId;

    @NotNull(message = "订单金额不能为空")
    @DecimalMin(value = "0.00", message = "订单金额不能小于0")
    private BigDecimal orderPrice;

    /**
     * 交易方式：1 校内当面交易（默认），2 在线模拟支付
     */
    private Byte tradeType = 1;

    /**
     * 约定校内自提时间
     */
    private String meetupTime;

    /**
     * 买家下单备注 / 议价说明
     */
    private String orderRemark;
}
