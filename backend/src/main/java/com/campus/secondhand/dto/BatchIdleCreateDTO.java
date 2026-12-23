package com.campus.secondhand.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 毕业生批量发布闲置请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BatchIdleCreateDTO {

    @NotEmpty(message = "批量发布列表不能为空")
    @Valid
    private List<IdleItemCreateDTO> items;
}
