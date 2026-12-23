package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新订单状态/支付/面交信息请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderUpdateDTO {

    @NotNull(message = "订单ID不能为空")
    private Long id;

    private Byte orderStatus;

    private Byte paymentStatus;

    private String paymentWay;

    private Byte tradeType;

    private String meetupTime;

    private String orderRemark;

    private String cancelReason;
}
