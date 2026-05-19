package com.lab16.module.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data transfer object for email code login requests.
 */
@Data
public class EmailCodeLoginDTO {

    @Email
    @NotBlank
    private String email;
    @NotBlank
    private String code;
}
