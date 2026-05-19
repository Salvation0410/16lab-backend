package com.lab16.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data transfer object for set password requests.
 */
@Data
public class SetPasswordDTO {

    @NotBlank
    @Size(min = 6, max = 32)
    private String password;
}
