package com.lab16.module.admin.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * View object for admin user responses.
 */
@Data
public class AdminUserVO {

    private Long id;
    private String username;
    private String email;
    private String role;
    private String status;
    private String nickname;
    private String avatarUrl;
    private String currentMbti;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
}
