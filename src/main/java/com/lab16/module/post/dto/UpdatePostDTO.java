package com.lab16.module.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

/**
 * Data transfer object for update post requests.
 */
@Data
public class UpdatePostDTO {

    @NotBlank
    @Size(max = 100)
    private String title;
    private String content;
    @Size(max = 9)
    private List<String> imageUrls;
    @Size(max = 10)
    private List<String> tags;
}
