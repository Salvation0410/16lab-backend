package com.lab16.module.admin.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 后台评论响应视图对象。
 */
@Data
public class AdminCommentVO {

    private Long id;
    private Long postId;
    private String postTitle;
    private Long userId;
    private String userNickname;
    private Long parentId;
    private Long rootId;
    private String content;
    private Integer likeCount;
    private String status;
    private Long deletedBy;
    private LocalDateTime deleteTime;
    private LocalDateTime createTime;
}