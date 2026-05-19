package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.admin.vo.AdminNotificationVO;
import com.lab16.module.interaction.dto.AdminBroadcastNotificationDTO;
import com.lab16.module.interaction.dto.AdminNotificationDTO;
import com.lab16.module.interaction.dto.AdminUpdateNotificationDTO;
import com.lab16.module.interaction.entity.Notification;
import com.lab16.module.interaction.mapper.NotificationMapper;
import com.lab16.module.interaction.service.NotificationService;
import com.lab16.module.user.entity.User;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserMapper;
import com.lab16.module.user.mapper.UserProfileMapper;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for admin notification operations.
 */
@RestController
@RequestMapping("/api/admin/notifications")
public class AdminNotificationController {

    private final NotificationMapper notificationMapper;
    private final NotificationService notificationService;
    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;

    public AdminNotificationController(
            NotificationMapper notificationMapper,
            NotificationService notificationService,
            UserMapper userMapper,
            UserProfileMapper userProfileMapper) {
        this.notificationMapper = notificationMapper;
        this.notificationService = notificationService;
        this.userMapper = userMapper;
        this.userProfileMapper = userProfileMapper;
    }

    @GetMapping
    public Result<PageResult<AdminNotificationVO>> page(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) Integer isRead,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Notification> result = notificationMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Notification>()
                .eq(userId != null, Notification::getUserId, userId)
                .eq(StringUtils.hasText(type), Notification::getType, type)
                .eq(StringUtils.hasText(targetType), Notification::getTargetType, targetType)
                .eq(isRead != null, Notification::getIsRead, isRead)
                .and(StringUtils.hasText(keyword), wrapper -> wrapper
                        .like(Notification::getTitle, keyword)
                        .or()
                        .like(Notification::getContent, keyword))
                .ge(StringUtils.hasText(startDate), Notification::getCreateTime, parseStart(startDate))
                .le(StringUtils.hasText(endDate), Notification::getCreateTime, parseEnd(endDate))
                .orderByDesc(Notification::getCreateTime));
        return Result.success(new PageResult<>(result.getRecords().stream().map(this::toVO).toList(), result.getTotal(), page, size));
    }

    /**
     * Sends to user for the API request.
     */
    @PostMapping
    public Result<Void> sendToUser(@Valid @RequestBody AdminNotificationDTO dto) {
        requireUser(dto.getUserId());
        notificationService.create(dto.getUserId(), "SYSTEM", dto.getTitle(), dto.getContent(), dto.getTargetType(), dto.getTargetId());
        return Result.success();
    }

    /**
     * Handles the broadcast flow for the API request.
     */
    @PostMapping("/broadcast")
    public Result<Integer> broadcast(@Valid @RequestBody AdminBroadcastNotificationDTO dto) {
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>().eq(User::getStatus, "NORMAL"));
        for (User user : users) {
            notificationService.create(user.getId(), "SYSTEM", dto.getTitle(), dto.getContent(), dto.getTargetType(), dto.getTargetId());
        }
        return Result.success(users.size());
    }

    /**
     * Updates the requested resource for the API request.
     */
    @PutMapping("/{id}")
    public Result<AdminNotificationVO> update(@PathVariable Long id, @Valid @RequestBody AdminUpdateNotificationDTO dto) {
        Notification notification = requireNotification(id);
        if (dto.getTitle() != null) {
            notification.setTitle(dto.getTitle());
        }
        if (dto.getContent() != null) {
            notification.setContent(dto.getContent());
        }
        if (dto.getTargetType() != null) {
            notification.setTargetType(dto.getTargetType());
        }
        if (dto.getTargetId() != null) {
            notification.setTargetId(dto.getTargetId());
        }
        if (dto.getIsRead() != null) {
            notification.setIsRead(dto.getIsRead() == 1 ? 1 : 0);
        }
        notificationMapper.updateById(notification);
        return Result.success(toVO(notificationMapper.selectById(id)));
    }

    /**
     * Deletes the requested resource for the API request.
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        requireNotification(id);
        notificationMapper.deleteById(id);
        return Result.success();
    }

    /**
     * Converts data to vo for the API request.
     */
    private AdminNotificationVO toVO(Notification notification) {
        AdminNotificationVO vo = new AdminNotificationVO();
        vo.setId(notification.getId());
        vo.setUserId(notification.getUserId());
        vo.setType(notification.getType());
        vo.setTitle(notification.getTitle());
        vo.setContent(notification.getContent());
        vo.setTargetType(notification.getTargetType());
        vo.setTargetId(notification.getTargetId());
        vo.setIsRead(notification.getIsRead());
        vo.setCreateTime(notification.getCreateTime());
        User user = userMapper.selectById(notification.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
        }
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, notification.getUserId()));
        if (profile != null) {
            vo.setUserNickname(profile.getNickname());
        }
        return vo;
    }

    /**
     * Returns notification and fails when it is unavailable.
     */
    private Notification requireNotification(Long id) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null) {
            throw new BusinessException("通知不存在");
        }
        return notification;
    }

    /**
     * Returns user and fails when it is unavailable.
     */
    private void requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || !"NORMAL".equals(user.getStatus())) {
            throw new BusinessException("用户不存在或状态不可用");
        }
    }

    /**
     * Parses start for the API request.
     */
    private LocalDateTime parseStart(String date) {
        return StringUtils.hasText(date) ? LocalDate.parse(date).atStartOfDay() : null;
    }

    /**
     * Parses end for the API request.
     */
    private LocalDateTime parseEnd(String date) {
        return StringUtils.hasText(date) ? LocalDate.parse(date).plusDays(1).atStartOfDay().minusNanos(1) : null;
    }
}
