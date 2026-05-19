package com.lab16.module.interaction.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for community follow data.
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
