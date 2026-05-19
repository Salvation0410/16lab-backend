package com.lab16.module.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data transfer object for ai chat requests.
 */
@Data
public class AiChatDTO {

    @NotBlank
    private String content;
    private String mbtiUsed;
}
