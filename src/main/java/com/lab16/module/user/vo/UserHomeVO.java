package com.lab16.module.user.vo;

import lombok.Data;

/**
 * 用户主页响应视图对象。
 */
@Data
public class UserHomeVO {

    private Long userId;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private String currentMbti;
    private Boolean mbtiVisible;
    private Integer likeCount;
    private Integer postCount;
    private Integer favoriteCount;
    private Integer followingCount;
    private Integer followerCount;
    private Boolean followed;
}