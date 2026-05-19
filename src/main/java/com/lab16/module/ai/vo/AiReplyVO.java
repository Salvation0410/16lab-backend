package com.lab16.module.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * View object for ai reply responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiReplyVO {

    private Long userMessageId;
    private Long assistantMessageId;
    private String reply;
}
