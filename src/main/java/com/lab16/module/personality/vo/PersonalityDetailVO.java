package com.lab16.module.personality.vo;

import lombok.Data;

/**
 * 人格详情响应视图对象。
 */
@Data
public class PersonalityDetailVO extends PersonalityCardVO {

    private String description;
    private String strengths;
    private String weaknesses;
    private String socialStyle;
    private String workStyle;
    private String relationshipStyle;
}