package com.lab16.module.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * View object for captcha responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaptchaVO {

    private String uuid;
    private String imageBase64;
}
