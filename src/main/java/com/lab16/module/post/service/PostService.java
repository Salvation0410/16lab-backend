package com.lab16.module.post.service;

import com.lab16.common.result.PageResult;
import com.lab16.module.post.dto.CreatePostDTO;
import com.lab16.module.post.dto.UpdatePostDTO;
import com.lab16.module.post.vo.PostCardVO;
import com.lab16.module.post.vo.PostDetailVO;
import com.lab16.module.post.vo.PostSubmitVO;

/**
 * 定义帖子相关业务能力的服务接口。
 */
public interface PostService {

    PageResult<PostCardVO> hotPosts(Integer page, Integer size);

    PageResult<PostCardVO> followingPosts(Long userId, Integer page, Integer size);

    PageResult<PostCardVO> tagPosts(String tagName, Integer page, Integer size);

    PageResult<PostCardVO> communityPosts(Long communityId, String sort, Integer page, Integer size);

    PostDetailVO detail(Long id, Long currentUserId);

    PostSubmitVO create(CreatePostDTO dto, Long userId);

    PostSubmitVO edit(Long id, UpdatePostDTO dto, Long userId);

    void increaseView(Long id);

    void delete(Long id, Long userId);
}