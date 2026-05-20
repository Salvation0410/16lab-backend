package com.lab16.module.user.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * MBTI 历史响应视图对象。
 */
@Data
public class MbtiHistoryVO {

    private String mbti;
    private String variant;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}