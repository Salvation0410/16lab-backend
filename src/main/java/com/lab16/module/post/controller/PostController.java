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
 * 处理帖子相关请求的控制器。
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * 查询热门帖子列表。
     */
    @GetMapping("/hot")
    public Result<PageResult<PostCardVO>> hot(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(postService.hotPosts(page, size));
    }

    /**
     * 查询关注流帖子列表。
     */
    @GetMapping("/following")
    public Result<PageResult<PostCardVO>> following(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(postService.followingPosts(SecurityUtils.requireUserId(), page, size));
    }

    /**
     * 按标签查询帖子列表。
     */
    @GetMapping("/by-tag")
    public Result<PageResult<PostCardVO>> byTag(@RequestParam String tag, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(postService.tagPosts(tag, page, size));
    }

    /**
     * 查询帖子详情。
     */
    @GetMapping("/{id}")
    public Result<PostDetailVO> detail(@PathVariable Long id) {
        return Result.success(postService.detail(id, SecurityUtils.getCurrentUserId()));
    }

    /**
     * 创建帖子。
     */
    @PostMapping
    public Result<PostSubmitVO> create(@Valid @RequestBody CreatePostDTO dto) {
        return Result.success(postService.create(dto, SecurityUtils.requireUserId()));
    }

    /**
     * 更新帖子。
     */
    @PutMapping("/{id}")
    public Result<PostSubmitVO> edit(@PathVariable Long id, @Valid @RequestBody UpdatePostDTO dto) {
        return Result.success(postService.edit(id, dto, SecurityUtils.requireUserId()));
    }

    /**
     * 记录帖子浏览次数。
     */
    @PostMapping("/{id}/view")
    public Result<Void> view(@PathVariable Long id) {
        postService.increaseView(id);
        return Result.success();
    }

    /**
     * 删除帖子。
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        postService.delete(id, SecurityUtils.requireUserId());
        return Result.success();
    }
}