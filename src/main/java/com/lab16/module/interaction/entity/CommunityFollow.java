package com.lab16.module.interaction.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 社区关注对应的持久化实体。
 */
@Data
@TableName("community_follow")
public class CommunityFollow {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long communityId;
    private LocalDateTime createTime;
}