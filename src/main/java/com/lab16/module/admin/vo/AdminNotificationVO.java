package com.lab16.module.admin.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 后台通知响应视图对象。
 */
@Data
public class AdminNotificationVO {

    private Long id;
    private Long userId;
    private String username;
    private String userNickname;
    private String type;
    private String title;
    private String content;
    private String targetType;
    private Long targetId;
    private Integer isRead;
    private LocalDateTime createTime;
}