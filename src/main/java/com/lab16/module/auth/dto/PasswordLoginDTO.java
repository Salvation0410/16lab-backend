package com.lab16.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data transfer object for password login requests.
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
