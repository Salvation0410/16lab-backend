package com.lab16.module.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data transfer object for send email code requests.
 */
@Data
public class SendEmailCodeDTO {

    @Email
    @NotBlank
    private String email;
    @NotBlank
    private String scene;
}
