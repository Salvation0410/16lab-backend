package com.lab16.module.community.vo;

import lombok.Data;

/**
 * 社区响应视图对象。
 */
@Data
public class CommunityVO {

    private Long id;
    private String name;
    private String code;
    private String type;
    private String description;
    private String coverUrl;
    private Integer postCount;
    private Integer followCount;
}