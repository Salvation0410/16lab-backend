package com.lab16.module.mbti.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for mbti question data.
 */
@Data
@TableName("mbti_question")
public class MbtiQuestion {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String dimension;
    private Integer sortOrder;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
