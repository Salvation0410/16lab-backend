package com.lab16.module.user.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data transfer object for update profile requests.
 */
@Data
public class UpdateProfileDTO {

    @Size(max = 50)
    private String nickname;
    private String avatarUrl;
    @Size(max = 300)
    private String bio;
}
