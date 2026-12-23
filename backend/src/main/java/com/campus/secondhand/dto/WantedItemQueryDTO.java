package com.campus.secondhand.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 求购广场检索条件 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WantedItemQueryDTO extends PageQueryDTO {

    private String keyword;

    private Integer categoryLabel;

    /**
     * 默认仅展示求购中(1)，也可传 2 查看已求到或 0/null 查看全部非删除
     */
    private Integer status = 1;
}
