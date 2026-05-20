package com.lab16.module.search.vo;

import lombok.Data;

/**
 * 搜索用户响应视图对象。
 */
@Data
public class SearchUserVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatarUrl;
    private String currentMbti;
    private Boolean mbtiVisible;
}