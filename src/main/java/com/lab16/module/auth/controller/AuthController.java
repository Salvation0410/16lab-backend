package com.lab16.module.auth.controller;

import com.lab16.common.result.Result;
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
 * REST controller for auth operations.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Creates the login captcha payload for the API request.
     */
    @GetMapping("/captcha")
    public Result<CaptchaVO> captcha() {
        return Result.success(authService.captcha());
    }

    /**
     * Sends email code for the API request.
     */
    @PostMapping("/email-code")
    public Result<Void> sendEmailCode(@Valid @RequestBody SendEmailCodeDTO dto) {
        authService.sendEmailCode(dto);
        return Result.success();
    }

    /**
     * Registers by email for the API request.
     */
    @PostMapping("/register/email")
    public Result<Void> registerByEmail(@Valid @RequestBody EmailRegisterDTO dto) {
        authService.registerByEmail(dto);
        return Result.success();
    }

    /**
     * Authenticates a user with password credentials for the API request.
     */
    @PostMapping("/login/password")
    public Result<LoginVO> passwordLogin(@Valid @RequestBody PasswordLoginDTO dto) {
        return Result.success(authService.passwordLogin(dto));
    }

    /**
     * Authenticates a user with an email code for the API request.
     */
    @PostMapping("/login/email-code")
    public Result<LoginVO> emailCodeLogin(@Valid @RequestBody EmailCodeLoginDTO dto) {
        return Result.success(authService.emailCodeLogin(dto));
    }

    /**
     * Handles the set password flow for the API request.
     */
    @PostMapping("/set-password")
    public Result<Void> setPassword(@Valid @RequestBody SetPasswordDTO dto) {
        authService.setPassword(dto, SecurityUtils.requireUserId());
        return Result.success();
    }

    /**
     * Returns the current authenticated user context.
     */
    @GetMapping("/me")
    public Result<LoginVO> me() {
        return Result.success(authService.me(SecurityUtils.requireUserId()));
    }

    /**
     * Completes the logout request for the API request.
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
