package com.lab16.module.personality.vo;

import lombok.Data;

/**
 * View object for personality variant responses.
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
