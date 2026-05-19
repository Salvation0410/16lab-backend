package com.lab16.module.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for user profile data.
 */
@Data
@TableName("user_profile")
public class UserProfile {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private String currentMbti;
    private String currentMbtiVariant;
    private Integer mbtiVisible;
    private Integer mbtiHistoryVisible;
    private Integer likeCount;
    private Integer postCount;
    private Integer favoriteCount;
    private Integer followingCount;
    private Integer followerCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
