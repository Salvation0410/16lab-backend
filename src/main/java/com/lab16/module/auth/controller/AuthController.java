package com.lab16.module.auth.controller;

import com.lab16.common.result.Result;
import com.lab16.module.auth.dto.AccountRegisterDTO;
import com.lab16.module.auth.dto.EmailCodeLoginDTO;
import com.lab16.module.auth.dto.EmailRegisterDTO;
import com.lab16.module.auth.dto.PasswordLoginDTO;
import com.lab16.module.auth.dto.SendEmailCodeDTO;
import com.lab16.module.auth.dto.SetPasswordDTO;
import com.lab16.module.auth.service.AuthService;
import com.lab16.module.auth.vo.CaptchaVO;
import com.lab16.module.auth.vo.LoginVO;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 处理认证相关请求的控制器。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 生成登录图形验证码。
     */
    @GetMapping("/captcha")
    public Result<CaptchaVO> captcha() {
        return Result.success(authService.captcha());
    }

    /**
     * 发送邮箱验证码。
     */
    @PostMapping("/email-code")
    public Result<Void> sendEmailCode(@Valid @RequestBody SendEmailCodeDTO dto) {
        authService.sendEmailCode(dto);
        return Result.success();
    }

    /**
     * 通过账号密码完成注册。
     */
    @PostMapping("/register/account")
    public Result<Void> registerByAccount(@Valid @RequestBody AccountRegisterDTO dto) {
        authService.registerByAccount(dto);
        return Result.success();
    }

    /**
     * 通过邮箱完成注册。
     */
    @PostMapping("/register/email")
    public Result<Void> registerByEmail(@Valid @RequestBody EmailRegisterDTO dto) {
        authService.registerByEmail(dto);
        return Result.success();
    }

    /**
     * 使用账号密码登录。
     */
    @PostMapping("/login/password")
    public Result<LoginVO> passwordLogin(@Valid @RequestBody PasswordLoginDTO dto) {
        return Result.success(authService.passwordLogin(dto));
    }

    /**
     * 使用邮箱验证码登录。
     */
    @PostMapping("/login/email-code")
    public Result<LoginVO> emailCodeLogin(@Valid @RequestBody EmailCodeLoginDTO dto) {
        return Result.success(authService.emailCodeLogin(dto));
    }

    /**
     * 设置登录密码。
     */
    @PostMapping("/set-password")
    public Result<Void> setPassword(@Valid @RequestBody SetPasswordDTO dto) {
        authService.setPassword(dto, SecurityUtils.requireUserId());
        return Result.success();
    }

    /**
     * 获取当前登录用户信息。
     */
    @GetMapping("/me")
    public Result<LoginVO> me() {
        return Result.success(authService.me(SecurityUtils.requireUserId()));
    }

    /**
     * 处理退出登录请求。
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
