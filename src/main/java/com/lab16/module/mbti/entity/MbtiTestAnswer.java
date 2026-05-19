package com.lab16.module.mbti.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for mbti test answer data.
 */
@Data
@TableName("mbti_test_answer")
public class MbtiTestAnswer {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recordId;
    private Long questionId;
    private Long optionId;
    private String direction;
    private Integer score;
    private LocalDateTime createTime;
}
