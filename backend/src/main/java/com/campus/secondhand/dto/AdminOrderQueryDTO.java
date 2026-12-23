package com.campus.secondhand.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员订单查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminOrderQueryDTO extends PageQueryDTO {

    private String searchValue;
}
