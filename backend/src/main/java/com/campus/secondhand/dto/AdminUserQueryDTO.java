package com.campus.secondhand.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员用户查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminUserQueryDTO extends PageQueryDTO {

    private String searchValue;

    private Integer mode;

    private Integer status;
}
