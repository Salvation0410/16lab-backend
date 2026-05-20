package com.lab16.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 用户 MBTI 历史对应的持久化实体。
 */
@Data
@TableName("user_mbti_history")
public class UserMbtiHistory {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String mbti;
    private String variant;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer visible;
    private LocalDateTime createTime;
}