package com.lab16.module.community.controller;

import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.post.service.PostService;
import com.lab16.module.post.vo.PostCardVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for community post operations.
 */
@RestController
@RequestMapping("/api/communities")
public class CommunityPostController {

    private final PostService postService;

    public CommunityPostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/{id}/posts")
    public Result<PageResult<PostCardVO>> posts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "hot") String sort,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(postService.communityPosts(id, sort, page, size));
    }
}
