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
 * 处理评论相关请求的控制器。
 */
@RestController
@RequestMapping("/api")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /**
     * 查询评论列表。
     */
    @GetMapping("/posts/{postId}/comments")
    public Result<PageResult<CommentVO>> list(@PathVariable Long postId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(commentService.list(postId, page, size));
    }

    /**
     * 创建评论。
     */
    @PostMapping("/posts/{postId}/comments")
    public Result<CommentVO> create(@PathVariable Long postId, @Valid @RequestBody CreateCommentDTO dto) {
        return Result.success(commentService.create(postId, dto, SecurityUtils.requireUserId()));
    }

    /**
     * 回复评论。
     */
    @PostMapping("/comments/{id}/reply")
    public Result<CommentVO> reply(@PathVariable Long id, @Valid @RequestBody CreateCommentDTO dto) {
        return Result.success(commentService.reply(id, dto, SecurityUtils.requireUserId()));
    }

    /**
     * 删除评论。
     */
    @DeleteMapping("/comments/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.delete(id, SecurityUtils.requireUserId());
        return Result.success();
    }
}