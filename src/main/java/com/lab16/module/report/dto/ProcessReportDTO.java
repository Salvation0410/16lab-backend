package com.lab16.module.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 处理举报请求参数对象。
 */
@Data
public class ProcessReportDTO {

    @NotBlank
    private String status;
    @Size(max = 300)
    private String handleResult;
}