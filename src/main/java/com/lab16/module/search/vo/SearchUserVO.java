package com.lab16.module.search.vo;

import lombok.Data;

/**
 * View object for search user responses.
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
