package com.lab16.module.user.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * View object for mbti history responses.
 */
@Data
public class MbtiHistoryVO {

    private String mbti;
    private String variant;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
