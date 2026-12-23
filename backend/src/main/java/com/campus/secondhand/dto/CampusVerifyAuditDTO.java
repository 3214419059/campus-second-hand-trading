package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理员审核校园实名认证 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CampusVerifyAuditDTO {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 审核结果：2 通过、3 驳回
     */
    @NotNull(message = "审核状态不能为空")
    private Byte authStatus;

    private String authRemark;
}
