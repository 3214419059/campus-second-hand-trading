package com.campus.secondhand.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员闲置商品查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminIdleQueryDTO extends PageQueryDTO {

    private String findValue;

    private Integer status;
}
