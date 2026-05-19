package com.lab16.module.post.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * View object for post card responses.
 */
@Data
public class PostCardVO {

    private Long id;
    private Long userId;
    private Long communityId;
    private String title;
    private String coverUrl;
    private Integer viewCount;
    private Integer likeCount;
    private Integer favoriteCount;
    private Integer commentCount;
    private LocalDateTime publishTime;
}
