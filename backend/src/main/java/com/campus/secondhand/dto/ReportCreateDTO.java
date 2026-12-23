package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户提交违规商品反馈 / 交易纠纷举报 DTO
 * - 违规商品反馈：传 idleId
 * - 交易纠纷举报：传 orderId（后端自动关联商品与交易对方）
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ReportCreateDTO {

    private Long idleId;

    private Long orderId;

    private String reportScene;

    @NotBlank(message = "请选择举报类型")
    private String reasonType;

    @NotBlank(message = "请填写具体举报说明")
    private String reasonDetail;

    private String evidenceUrls;
}
