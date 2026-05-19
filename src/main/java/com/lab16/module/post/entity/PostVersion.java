package com.lab16.module.post.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for post version data.
 */
@Data
@TableName("post_version")
public class PostVersion {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long postId;
    private Long userId;
    private Long communityId;
    private Integer versionNo;
    private String versionType;
    private String title;
    private String content;
    private String auditStatus;
    private String rejectReason;
    private Long auditorId;
    private LocalDateTime auditTime;
    private LocalDateTime createTime;
}
