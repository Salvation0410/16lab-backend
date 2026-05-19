package com.lab16.module.post.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * View object for post submit responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostSubmitVO {

    private Long postId;
    private Long versionId;
    private String auditStatus;
}
