package com.lab16.module.personality.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for personality variant data.
 */
@Data
@TableName("personality_variant")
public class PersonalityVariant {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long personalityId;
    private String variant;
    private String code;
    private String summary;
    private String description;
    private String pressureStyle;
    private String decisionStyle;
    private String growthAdvice;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
