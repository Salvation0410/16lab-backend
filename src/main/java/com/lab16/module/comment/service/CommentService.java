package com.lab16.module.comment.service;

import com.lab16.common.result.PageResult;
import com.lab16.module.comment.dto.CreateCommentDTO;
import com.lab16.module.comment.vo.CommentVO;

/**
 * Service contract for comment operations.
 */
public interface CommentService {

    PageResult<CommentVO> list(Long postId, Integer page, Integer size);

    CommentVO create(Long postId, CreateCommentDTO dto, Long userId);

    CommentVO reply(Long commentId, CreateCommentDTO dto, Long userId);

    void delete(Long commentId, Long userId);
}
