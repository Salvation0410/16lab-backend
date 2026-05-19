package com.lab16.module.search.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * View object for search post responses.
 */
@Data
public class SearchPostVO {

    private Long id;
    private Long userId;
    private Long communityId;
    private String title;
    private String coverUrl;
    private Integer viewCount;
    private Integer likeCount;
    private LocalDateTime publishTime;
}
