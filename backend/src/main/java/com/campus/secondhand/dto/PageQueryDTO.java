package com.campus.secondhand.dto;

import lombok.Data;

/**
 * 通用分页查询入参 DTO
 */
@Data
public class PageQueryDTO {

    private Integer page;

    private Integer nums;

    public int getSafePage() {
        return (page != null && page > 0) ? page : 1;
    }

    public int getSafeNums() {
        return (nums != null && nums > 0) ? nums : 8;
    }
}
