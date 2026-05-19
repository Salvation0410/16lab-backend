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
 * REST controller for interaction operations.
 */
@RestController
@RequestMapping("/api")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    /**
     * Handles the like post flow for the API request.
     */
    @PostMapping("/posts/{id}/like")
    public Result<ToggleResultVO> likePost(@PathVariable Long id) {
        return Result.success(interactionService.togglePostLike(id, SecurityUtils.requireUserId()));
    }

    /**
     * Handles the like comment flow for the API request.
     */
    @PostMapping("/comments/{id}/like")
    public Result<ToggleResultVO> likeComment(@PathVariable Long id) {
        return Result.success(interactionService.toggleCommentLike(id, SecurityUtils.requireUserId()));
    }

    /**
     * Handles the favorite flow for the API request.
     */
    @PostMapping("/posts/{id}/favorite")
    public Result<ToggleResultVO> favorite(@PathVariable Long id) {
        return Result.success(interactionService.toggleFavorite(id, SecurityUtils.requireUserId()));
    }

    /**
     * Handles the follow flow for the API request.
     */
    @PostMapping("/users/{id}/follow")
    public Result<ToggleResultVO> follow(@PathVariable Long id) {
        return Result.success(interactionService.toggleFollow(id, SecurityUtils.requireUserId()));
    }

    /**
     * Handles the follow community flow for the API request.
     */
    @PostMapping("/communities/{id}/follow")
    public Result<ToggleResultVO> followCommunity(@PathVariable Long id) {
        return Result.success(interactionService.toggleCommunityFollow(id, SecurityUtils.requireUserId()));
    }
}
