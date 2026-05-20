package com.lab16.module.personality.vo;

import lombok.Data;

/**
 * 人格变体响应视图对象。
 */
@Data
public class PersonalityVariantVO {

    private Long id;
    private String variant;
    private String code;
    private String summary;
    private String description;
    private String pressureStyle;
    private String decisionStyle;
    private String growthAdvice;
}