package com.lab16.module.personality.vo;

import lombok.Data;

/**
 * 人格卡片响应视图对象。
 */
@Data
public class PersonalityCardVO {

    private Long id;
    private String code;
    private String nameCn;
    private String groupName;
    private String summary;
    private String coverUrl;
    private Long communityId;
}