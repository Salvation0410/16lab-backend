package com.lab16.module.ai.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * View object for ai conversation responses.
 */
@Data
public class AiConversationVO {

    private Long id;
    private String title;
    private String mbtiUsed;
    private String modelName;
    private LocalDateTime createTime;
}
