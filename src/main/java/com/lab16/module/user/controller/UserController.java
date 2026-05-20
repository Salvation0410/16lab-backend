package com.lab16.module.user.controller;

import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.post.vo.PostCardVO;
import com.lab16.module.user.dto.UpdateMbtiDTO;
import com.lab16.module.user.dto.UpdateProfileDTO;
import com.lab16.module.user.service.UserProfileService;
import com.lab16.module.user.vo.MbtiHistoryVO;
import com.lab16.module.user.vo.UserHomeVO;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 处理用户相关请求的控制器。
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private final UserProfileService userProfileService;

    public UserController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    /**
     * 获取用户主页信息。
     */
    @GetMapping("/users/{id}")
    public Result<UserHomeVO> home(@PathVariable Long id) {
        return Result.success(userProfileService.getUserHome(id, SecurityUtils.getCurrentUserId()));
    }

    /**
     * 获取 MBTI 历史记录。
     */
    @GetMapping("/users/{id}/mbti-history")
    public Result<List<MbtiHistoryVO>> mbtiHistory(@PathVariable Long id) {
        return Result.success(userProfileService.getMbtiHistory(id, SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/users/{id}/posts")
    public Result<PageResult<PostCardVO>> posts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(userProfileService.getUserPosts(id, page, size));
    }

    @GetMapping("/users/{id}/favorites")
    public Result<PageResult<PostCardVO>> favorites(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(userProfileService.getUserFavorites(id, SecurityUtils.getCurrentUserId(), page, size));
    }

    /**
     * 更新用户资料。
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileDTO dto) {
        userProfileService.updateProfile(dto, SecurityUtils.requireUserId());
        return Result.success();
    }

    /**
     * 更新用户 MBTI 信息。
     */
    @PutMapping("/profile/mbti")
    public Result<Void> updateMbti(@Valid @RequestBody UpdateMbtiDTO dto) {
        userProfileService.updateMbti(dto, SecurityUtils.requireUserId());
        return Result.success();
    }
}