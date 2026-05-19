package com.lab16.module.post.vo;

import java.util.List;
import lombok.Data;

/**
 * View object for post detail responses.
 */
@Data
public class PostDetailVO extends PostCardVO {

    private String content;
    private List<String> imageUrls;
    private List<String> tags;
    private List<ImageItemVO> images;
    private List<TagItemVO> tagItems;
    private AuthorVO author;
    private CommunityVO community;
    private Boolean liked;
    private Boolean favorited;

    @Data
    public static class ImageItemVO {
        private Long id;
        private String url;
        private Integer sortOrder;
    }

    @Data
    public static class TagItemVO {
        private Long id;
        private String name;
        private Integer useCount;
    }

    @Data
    public static class AuthorVO {
        private Long userId;
        private String nickname;
        private String avatarUrl;
        private String currentMbti;
        private Boolean mbtiVisible;
    }

    @Data
    public static class CommunityVO {
        private Long id;
        private String name;
        private String code;
        private String type;
    }
}
