package com.lab16.module.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

/**
 * 创建帖子请求参数对象。
 */
@Data
public class CreatePostDTO {

    @NotNull
    private Long communityId;
    @NotBlank
    @Size(max = 100)
    private String title;
    private String content;
    @Size(max = 9)
    private List<String> imageUrls;
    @Size(max = 10)
    private List<String> tags;
}