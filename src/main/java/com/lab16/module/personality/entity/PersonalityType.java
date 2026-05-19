package com.lab16.module.personality.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for personality type data.
 */
@Data
@TableName("personality_type")
public class PersonalityType {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private String nameCn;
    private String groupName;
    private String summary;
    private String description;
    private String strengths;
    private String weaknesses;
    private String socialStyle;
    private String workStyle;
    private String relationshipStyle;
    private String coverUrl;
    private Long communityId;
    private Integer sortOrder;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
