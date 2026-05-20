package com.lab16.module.user.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 更新 MBTI请求参数对象。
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