package com.lab16.module.user.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * Data transfer object for update mbti requests.
 */
@Data
public class UpdateMbtiDTO {

    @Pattern(regexp = "^[IE][NS][TF][JP]$")
    private String mbti;
    @Pattern(regexp = "^[AT]?$")
    private String variant;
    private Boolean mbtiVisible;
    private Boolean historyVisible;
}
