package com.lab16.module.search.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 搜索帖子响应视图对象。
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