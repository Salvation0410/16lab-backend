package com.lab16.module.mbti.vo;

import java.util.List;
import lombok.Data;

/**
 * MBTI 题目响应视图对象。
 */
@Data
public class MbtiQuestionVO {

    private Long id;
    private String title;
    private String dimension;
    private Integer sortOrder;
    private List<OptionVO> options;

    @Data
    public static class OptionVO {
        private Long id;
        private String content;
        private Integer sortOrder;
    }
}