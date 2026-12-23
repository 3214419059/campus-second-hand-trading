package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员处理用户举报 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReportHandleDTO {

    @NotNull(message = "举报ID不能为空")
    private Long id;

    /**
     * 处理结果：1 举报成立并违规下架商品、2 驳回举报
     */
    @NotNull(message = "处理状态不能为空")
    private Byte status;

    private String handleRemark;

    /**
     * 举报成立时扣除被举报卖家信用分（默认 10 分）
     */
    private Integer deductCredit = 10;
}
