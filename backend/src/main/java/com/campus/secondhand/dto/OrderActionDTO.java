package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 订单语义流转动作 DTO（接单 / 拒绝 / 取消 / 支付 / 交接 / 确认收货）
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderActionDTO {

    @NotNull(message = "订单ID不能为空")
    private Long id;

    private String reason;

    private String paymentWay;

    private String meetupTime;

    private String orderRemark;
}
