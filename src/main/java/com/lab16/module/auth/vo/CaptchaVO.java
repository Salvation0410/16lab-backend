package com.lab16.module.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验证码响应视图对象。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaptchaVO {

    private String uuid;
    private String imageBase64;
}