package com.lab16.module.mbti.vo;

import java.util.List;
import lombok.Data;

/**
 * View object for mbti question responses.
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
