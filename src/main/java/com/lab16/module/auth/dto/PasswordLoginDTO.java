package com.lab16.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 密码登录请求参数对象。
 */
@Data
public class PasswordLoginDTO {

    @NotBlank
    private String account;
    @NotBlank
    private String password;
    @NotBlank
    private String captchaUuid;
    @NotBlank
    private String captchaCode;
}