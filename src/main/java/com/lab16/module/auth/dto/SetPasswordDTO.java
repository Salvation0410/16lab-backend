package com.lab16.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 设置密码请求参数对象。
 */
@Data
public class SetPasswordDTO {

    @NotBlank
    @Size(min = 6, max = 32)
    private String password;
}