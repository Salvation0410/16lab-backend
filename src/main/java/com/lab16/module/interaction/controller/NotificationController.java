package com.lab16.module.interaction.controller;

import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.interaction.service.NotificationService;
import com.lab16.module.interaction.vo.NotificationVO;
import com.lab16.security.SecurityUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for notification operations.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Result<PageResult<NotificationVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Boolean unreadOnly) {
        return Result.success(notificationService.list(SecurityUtils.requireUserId(), unreadOnly, page, size));
    }

    /**
     * Handles the unread count flow for the API request.
     */
    @GetMapping("/unread-count")
    public Result<Long> unreadCount() {
        return Result.success(notificationService.unreadCount(SecurityUtils.requireUserId()));
    }

    /**
     * Handles the mark read flow for the API request.
     */
    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        notificationService.markRead(id, SecurityUtils.requireUserId());
        return Result.success();
    }

    /**
     * Handles the mark all read flow for the API request.
     */
    @PutMapping("/read-all")
    public Result<Void> markAllRead() {
        notificationService.markAllRead(SecurityUtils.requireUserId());
        return Result.success();
    }
}
