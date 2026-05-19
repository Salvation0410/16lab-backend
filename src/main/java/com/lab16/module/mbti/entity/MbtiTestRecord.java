package com.lab16.module.mbti.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Persistence entity for mbti test record data.
 */
@Data
@TableName("mbti_test_record")
public class MbtiTestRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String resultMbti;
    private Integer eScore;
    private Integer iScore;
    private Integer sScore;
    private Integer nScore;
    private Integer tScore;
    private Integer fScore;
    private Integer jScore;
    private Integer pScore;
    private LocalDateTime createTime;
}
