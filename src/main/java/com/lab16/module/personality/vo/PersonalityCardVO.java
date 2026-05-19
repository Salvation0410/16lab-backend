package com.lab16.module.personality.vo;

import lombok.Data;

/**
 * View object for personality card responses.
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
