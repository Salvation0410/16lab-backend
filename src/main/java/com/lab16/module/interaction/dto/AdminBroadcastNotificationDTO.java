package com.lab16.module.interaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 后台广播通知请求参数对象。
 */
@Data
public class AdminBroadcastNotificationDTO {

    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题不能超过100个字符")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(max = 500, message = "内容不能超过500个字符")
    private String content;

    private String targetType;
    private Long targetId;
}