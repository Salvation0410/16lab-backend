package com.lab16.module.mbti.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

/**
 * Data transfer object for submit mbti test requests.
 */
@Data
public class SubmitMbtiTestDTO {

    @Valid
    @NotEmpty
    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        @NotNull
        private Long questionId;
        @NotNull
        private Long optionId;
    }
}
