package com.lab16.module.auth.service;

import com.lab16.module.auth.dto.AccountRegisterDTO;
import com.lab16.module.auth.dto.EmailCodeLoginDTO;
import com.lab16.module.auth.dto.EmailRegisterDTO;
import com.lab16.module.auth.dto.PasswordLoginDTO;
import com.lab16.module.auth.dto.SendEmailCodeDTO;
import com.lab16.module.auth.dto.SetPasswordDTO;
import com.lab16.module.auth.vo.CaptchaVO;
import com.lab16.module.auth.vo.LoginVO;

/**
 * 定义认证相关业务能力的服务接口。
 */
public interface AuthService {

    CaptchaVO captcha();

    void sendEmailCode(SendEmailCodeDTO dto);

    void registerByAccount(AccountRegisterDTO dto);

    void registerByEmail(EmailRegisterDTO dto);

    LoginVO passwordLogin(PasswordLoginDTO dto);

    LoginVO emailCodeLogin(EmailCodeLoginDTO dto);

    void setPassword(SetPasswordDTO dto, Long userId);

    LoginVO me(Long userId);
}
