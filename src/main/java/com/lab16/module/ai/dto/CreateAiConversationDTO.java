package com.lab16.module.ai.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建 AI 会话请求参数对象。
 */
@Data
public class CreateAiConversationDTO {

    @Size(max = 100)
    private String title;
    private String mbtiUsed;
}