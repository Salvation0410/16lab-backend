package com.lab16.module.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 对话消息响应视图对象。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiChatMessage {

    private String role;
    private String content;
}