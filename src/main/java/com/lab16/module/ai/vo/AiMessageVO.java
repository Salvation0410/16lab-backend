package com.lab16.module.ai.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * View object for ai message responses.
 */
@Data
public class AiMessageVO {

    private Long id;
    private String role;
    private String content;
    private LocalDateTime createTime;
}
