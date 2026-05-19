package com.lab16.module.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data transfer object for audit reject requests.
 */
@Data
public class AuditRejectDTO {

    @NotBlank
    @Size(max = 300)
    private String rejectReason;
}
