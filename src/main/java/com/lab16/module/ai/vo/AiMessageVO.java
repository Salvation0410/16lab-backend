package com.lab16.module.ai.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * AI 消息响应视图对象。
 */
@Data
public class AiMessageVO {

    private Long id;
    private String role;
    private String content;
    private LocalDateTime createTime;
}