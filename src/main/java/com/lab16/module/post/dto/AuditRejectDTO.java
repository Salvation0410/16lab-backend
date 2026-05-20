package com.lab16.module.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 审核 Reject请求参数对象。
 */
@Data
public class AuditRejectDTO {

    @NotBlank
    @Size(max = 300)
    private String rejectReason;
}