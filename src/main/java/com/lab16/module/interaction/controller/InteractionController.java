package com.lab16.module.interaction.controller;

import com.lab16.common.result.Result;
import com.lab16.module.interaction.service.InteractionService;
import com.lab16.module.interaction.vo.ToggleResultVO;
import com.lab16.security.SecurityUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 处理互动相关请求的控制器。
 */
@RestController
@RequestMapping("/api")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    /**
     * 处理点赞帖子逻辑。
     */
    @PostMapping("/posts/{id}/like")
    public Result<ToggleResultVO> likePost(@PathVariable Long id) {
        return Result.success(interactionService.togglePostLike(id, SecurityUtils.requireUserId()));
    }

    /**
     * 处理点赞评论逻辑。
     */
    @PostMapping("/comments/{id}/like")
    public Result<ToggleResultVO> likeComment(@PathVariable Long id) {
        return Result.success(interactionService.toggleCommentLike(id, SecurityUtils.requireUserId()));
    }

    /**
     * 处理收藏逻辑。
     */
    @PostMapping("/posts/{id}/favorite")
    public Result<ToggleResultVO> favorite(@PathVariable Long id) {
        return Result.success(interactionService.toggleFavorite(id, SecurityUtils.requireUserId()));
    }

    /**
     * 处理关注逻辑。
     */
    @PostMapping("/users/{id}/follow")
    public Result<ToggleResultVO> follow(@PathVariable Long id) {
        return Result.success(interactionService.toggleFollow(id, SecurityUtils.requireUserId()));
    }

    /**
     * 处理关注社区逻辑。
     */
    @PostMapping("/communities/{id}/follow")
    public Result<ToggleResultVO> followCommunity(@PathVariable Long id) {
        return Result.success(interactionService.toggleCommunityFollow(id, SecurityUtils.requireUserId()));
    }
}