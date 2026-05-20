package com.lab16.module.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 邮箱 Register请求参数对象。
 */
@Data
public class EmailRegisterDTO {

    @NotBlank
    private String username;
    @Email
    @NotBlank
    private String email;
    @NotBlank
    private String code;
    @NotBlank
    private String password;
}