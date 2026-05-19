package com.lab16.module.comment.controller;

import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.comment.dto.CreateCommentDTO;
import com.lab16.module.comment.service.CommentService;
import com.lab16.module.comment.vo.CommentVO;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for comment operations.
 */
@RestController
@RequestMapping("/api")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * Handles the list flow for the API request.
     */
    @GetMapping("/posts/{postId}/comments")
    public Result<PageResult<CommentVO>> list(@PathVariable Long postId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(commentService.list(postId, page, size));
    }

    /**
     * Creates the requested resource for the API request.
     */
    @PostMapping("/posts/{postId}/comments")
    public Result<CommentVO> create(@PathVariable Long postId, @Valid @RequestBody CreateCommentDTO dto) {
        return Result.success(commentService.create(postId, dto, SecurityUtils.requireUserId()));
    }

    /**
     * Creates a reply for the target resource for the API request.
     */
    @PostMapping("/comments/{id}/reply")
    public Result<CommentVO> reply(@PathVariable Long id, @Valid @RequestBody CreateCommentDTO dto) {
        return Result.success(commentService.reply(id, dto, SecurityUtils.requireUserId()));
    }

    /**
     * Deletes the requested resource for the API request.
     */
    @DeleteMapping("/comments/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.delete(id, SecurityUtils.requireUserId());
        return Result.success();
    }
}
