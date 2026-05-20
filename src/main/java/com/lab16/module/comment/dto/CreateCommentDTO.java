package com.lab16.module.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建评论请求参数对象。
 */
@Data
public class CreateCommentDTO {

    @NotBlank
    @Size(max = 1000)
    private String content;
}