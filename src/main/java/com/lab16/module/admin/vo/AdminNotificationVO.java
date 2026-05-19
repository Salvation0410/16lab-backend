package com.lab16.module.admin.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * View object for admin notification responses.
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
