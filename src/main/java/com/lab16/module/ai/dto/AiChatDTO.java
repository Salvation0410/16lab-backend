package com.lab16.module.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI 对话请求参数对象。
 */
@Data
public class AiChatDTO {

    @NotBlank
    private String content;
    private String mbtiUsed;
}