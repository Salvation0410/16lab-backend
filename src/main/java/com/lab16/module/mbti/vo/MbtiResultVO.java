package com.lab16.module.mbti.vo;

import java.util.Map;
import lombok.Data;

/**
 * MBTI 结果响应视图对象。
 */
@Data
public class MbtiResultVO {

    private Long recordId;
    private String resultMbti;
    private Map<String, Integer> dimensions;
}