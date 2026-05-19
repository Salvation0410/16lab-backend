package com.lab16.module.post.controller;

import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.post.dto.CreatePostDTO;
import com.lab16.module.post.dto.UpdatePostDTO;
import com.lab16.module.post.service.PostService;
import com.lab16.module.post.vo.PostCardVO;
import com.lab16.module.post.vo.PostDetailVO;
import com.lab16.module.post.vo.PostSubmitVO;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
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
 * REST controller for post operations.
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * Handles the hot flow for the API request.
     */
    @GetMapping("/hot")
    public Result<PageResult<PostCardVO>> hot(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(postService.hotPosts(page, size));
    }

    /**
     * Handles the following flow for the API request.
     */
    @GetMapping("/following")
    public Result<PageResult<PostCardVO>> following(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(postService.followingPosts(SecurityUtils.requireUserId(), page, size));
    }

    /**
     * Handles the by tag flow for the API request.
     */
    @GetMapping("/by-tag")
    public Result<PageResult<PostCardVO>> byTag(@RequestParam String tag, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(postService.tagPosts(tag, page, size));
    }

    /**
     * Loads the detailed view of the requested resource.
     */
    @GetMapping("/{id}")
    public Result<PostDetailVO> detail(@PathVariable Long id) {
        return Result.success(postService.detail(id, SecurityUtils.getCurrentUserId()));
    }

    /**
     * Creates the requested resource for the API request.
     */
    @PostMapping
    public Result<PostSubmitVO> create(@Valid @RequestBody CreatePostDTO dto) {
        return Result.success(postService.create(dto, SecurityUtils.requireUserId()));
    }

    /**
     * Updates the requested resource for the API request.
     */
    @PutMapping("/{id}")
    public Result<PostSubmitVO> edit(@PathVariable Long id, @Valid @RequestBody UpdatePostDTO dto) {
        return Result.success(postService.edit(id, dto, SecurityUtils.requireUserId()));
    }

    /**
     * Handles the view flow for the API request.
     */
    @PostMapping("/{id}/view")
    public Result<Void> view(@PathVariable Long id) {
        postService.increaseView(id);
        return Result.success();
    }

    /**
     * Deletes the requested resource for the API request.
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        postService.delete(id, SecurityUtils.requireUserId());
        return Result.success();
    }
}
