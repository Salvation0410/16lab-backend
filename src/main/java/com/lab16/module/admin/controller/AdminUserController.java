package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.admin.vo.AdminUserVO;
import com.lab16.module.user.entity.User;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserMapper;
import com.lab16.module.user.mapper.UserProfileMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.StringUtils;

/**
 * REST controller for admin user operations.
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;

    public AdminUserController(UserMapper userMapper, UserProfileMapper userProfileMapper) {
        this.userMapper = userMapper;
        this.userProfileMapper = userProfileMapper;
    }

    /**
     * Handles the page flow for the API request.
     */
    @GetMapping
    public Result<PageResult<AdminUserVO>> page(@RequestParam(required = false) String keyword, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Page<User> result = userMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<User>()
                .and(StringUtils.hasText(keyword), wrapper -> wrapper
                        .like(User::getUsername, keyword)
                        .or()
                        .like(User::getEmail, keyword))
                .orderByDesc(User::getCreateTime));
        return Result.success(new PageResult<>(result.getRecords().stream().map(this::toVO).toList(), result.getTotal(), page, size));
    }

    /**
     * Handles the ban flow for the API request.
     */
    @PutMapping("/{id}/ban")
    public Result<Void> ban(@PathVariable Long id) {
        updateStatus(id, "BANNED");
        return Result.success();
    }

    /**
     * Handles the unban flow for the API request.
     */
    @PutMapping("/{id}/unban")
    public Result<Void> unban(@PathVariable Long id) {
        updateStatus(id, "NORMAL");
        return Result.success();
    }

    /**
     * Updates status for the API request.
     */
    private void updateStatus(Long id, String status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    /**
     * Converts data to vo for the API request.
     */
    private AdminUserVO toVO(User user) {
        AdminUserVO vo = new AdminUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, user.getId()));
        if (profile != null) {
            vo.setNickname(profile.getNickname());
            vo.setAvatarUrl(profile.getAvatarUrl());
            vo.setCurrentMbti(profile.getCurrentMbti());
        }
        return vo;
    }
}
