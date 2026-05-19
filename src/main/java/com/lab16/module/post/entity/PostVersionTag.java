package com.lab16.module.post.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for post version tag data.
 */
@Data
@TableName("post_version_tag")
public class PostVersionTag {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long versionId;
    private Long tagId;
    private LocalDateTime createTime;
}
