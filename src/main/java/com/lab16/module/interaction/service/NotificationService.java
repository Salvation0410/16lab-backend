package com.lab16.module.interaction.service;

import com.lab16.common.result.PageResult;
import com.lab16.module.interaction.vo.NotificationVO;

/**
 * 定义通知相关业务能力的服务接口。
 */
public interface NotificationService {

    PageResult<NotificationVO> list(Long userId, Boolean unreadOnly, Integer page, Integer size);

    long unreadCount(Long userId);

    void markRead(Long notificationId, Long userId);

    void markAllRead(Long userId);

    void create(Long userId, String type, String title, String content, String targetType, Long targetId);
}