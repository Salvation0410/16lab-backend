package com.lab16.module.interaction.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 通知响应视图对象。
 */
@Data
public class NotificationVO {

    private Long id;
    private String type;
    private String title;
    private String content;
    private String targetType;
    private Long targetId;
    private Integer isRead;
    private LocalDateTime createTime;
}