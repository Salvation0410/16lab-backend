package com.lab16.module.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data transfer object for create comment requests.
 */
@Data
public class CreateCommentDTO {

    @NotBlank
    @Size(max = 1000)
    private String content;
}
