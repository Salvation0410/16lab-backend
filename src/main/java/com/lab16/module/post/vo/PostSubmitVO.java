package com.lab16.module.post.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子提交响应视图对象。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostSubmitVO {

    private Long postId;
    private Long versionId;
    private String auditStatus;
}