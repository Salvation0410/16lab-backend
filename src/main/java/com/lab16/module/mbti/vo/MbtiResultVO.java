package com.lab16.module.mbti.vo;

import java.util.Map;
import lombok.Data;

/**
 * View object for mbti result responses.
 */
@Data
public class MbtiResultVO {

    private Long recordId;
    private String resultMbti;
    private Map<String, Integer> dimensions;
}
