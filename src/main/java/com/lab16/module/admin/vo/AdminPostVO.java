package com.lab16.module.admin.vo;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * View object for admin post responses.
 */
@Data
public class AdminPostVO {

    private Long id;
    private Long userId;
    private String authorNickname;
    private String authorAvatarUrl;
    private Long communityId;
    private String communityName;
    private Long currentVersionId;
    private String title;
    private String content;
    private String coverUrl;
    private String status;
    private Integer viewCount;
    private Integer likeCount;
    private Integer favoriteCount;
    private Integer commentCount;
    private List<String> tags;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
