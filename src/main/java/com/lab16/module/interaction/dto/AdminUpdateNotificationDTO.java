package com.lab16.module.interaction.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data transfer object for admin update notification requests.
 */
@Data
public class AdminUpdateNotificationDTO {

    @Size(max = 100, message = "标题不能超过100个字符")
    private String title;

    @Size(max = 500, message = "内容不能超过500个字符")
    private String content;

    private String targetType;
    private Long targetId;
    private Integer isRead;
}
