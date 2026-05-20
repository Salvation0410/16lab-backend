package com.lab16.module.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建举报请求参数对象。
 */
@Data
public class CreateReportDTO {

    @NotBlank
    private String targetType;
    @NotNull
    private Long targetId;
    @NotBlank
    private String reasonType;
    @Size(max = 300)
    private String reasonDetail;
}