package com.lab16.module.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 邮箱验证码登录请求参数对象。
 */
@Data
public class EmailCodeLoginDTO {

    @Email
    @NotBlank
    private String email;
    @NotBlank
    private String code;
}