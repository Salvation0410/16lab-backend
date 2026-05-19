package com.lab16.module.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data transfer object for process report requests.
 */
@Data
public class ProcessReportDTO {

    @NotBlank
    private String status;
    @Size(max = 300)
    private String handleResult;
}
