package com.lab16.module.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 回复响应视图对象。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiReplyVO {

    private Long userMessageId;
    private Long assistantMessageId;
    private String reply;
}