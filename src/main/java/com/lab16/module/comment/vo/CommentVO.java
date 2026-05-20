package com.lab16.module.comment.vo;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 评论响应视图对象。
 */
@Data
public class CommentVO {

    private Long id;
    private Long postId;
    private Long userId;
    private Long parentId;
    private Long rootId;
    private String content;
    private Integer likeCount;
    private LocalDateTime createTime;
    private List<CommentVO> replies;
    private Integer replyCount;
}