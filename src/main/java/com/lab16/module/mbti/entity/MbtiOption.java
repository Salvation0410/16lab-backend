package com.lab16.module.mbti.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for mbti option data.
 */
@Data
@TableName("mbti_option")
public class MbtiOption {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long questionId;
    private String content;
    private String direction;
    private Integer score;
    private Integer sortOrder;
    private LocalDateTime createTime;
}
