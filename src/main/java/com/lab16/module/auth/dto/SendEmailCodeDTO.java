package com.lab16.module.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Send 邮箱验证码请求参数对象。
 */
@Data
public class SendEmailCodeDTO {

    @Email
    @NotBlank
    private String email;
    @NotBlank
    private String scene;
}