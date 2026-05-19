package com.lab16.module.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.common.exception.BusinessException;
import com.lab16.module.auth.dto.EmailCodeLoginDTO;
import com.lab16.module.auth.dto.EmailRegisterDTO;
import com.lab16.module.auth.dto.PasswordLoginDTO;
import com.lab16.module.auth.dto.SendEmailCodeDTO;
import com.lab16.module.auth.dto.SetPasswordDTO;
import com.lab16.module.auth.service.AuthService;
import com.lab16.module.auth.vo.CaptchaVO;
import com.lab16.module.auth.vo.LoginVO;
import com.lab16.module.user.entity.User;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserMapper;
import com.lab16.module.user.mapper.UserProfileMapper;
import com.lab16.security.JwtTokenProvider;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import javax.imageio.ImageIO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Service implementation for auth operations.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String CAPTCHA_PREFIX = "captcha:login:";
    private static final String EMAIL_CODE_PREFIX = "email:code:";
    private static final int EMAIL_SEND_INTERVAL_SECONDS = 60;
    private static final int EMAIL_DAILY_LIMIT = 10;

    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;
    private final StringRedisTemplate redisTemplate;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JavaMailSender javaMailSender;
    private final String mailFrom;

    public AuthServiceImpl(
            UserMapper userMapper,
            UserProfileMapper userProfileMapper,
            StringRedisTemplate redisTemplate,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            JavaMailSender javaMailSender,
            @Value("${spring.mail.username}") String mailFrom) {
        this.userMapper = userMapper;
        this.userProfileMapper = userProfileMapper;
        this.redisTemplate = redisTemplate;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.javaMailSender = javaMailSender;
        this.mailFrom = mailFrom;
    }

    /**
     * Creates the login captcha payload.
     */
    @Override
    public CaptchaVO captcha() {
        String uuid = UUID.randomUUID().toString();
        String code = randomNumericCode(4);
        redisTemplate.opsForValue().set(CAPTCHA_PREFIX + uuid, code, java.time.Duration.ofMinutes(5));
        return new CaptchaVO(uuid, generateCaptchaImage(code));
    }

    /**
     * Sends email code.
     */
    @Override
    public void sendEmailCode(SendEmailCodeDTO dto) {
        String key = emailCodeKey(dto.getScene(), dto.getEmail());
        long now = System.currentTimeMillis();
        Object lastSendTimestamp = redisTemplate.opsForHash().get(key, "lastSendTimestamp");
        if (lastSendTimestamp != null && now - Long.parseLong(lastSendTimestamp.toString()) < EMAIL_SEND_INTERVAL_SECONDS * 1000L) {
            throw new BusinessException("验证码发送过于频繁，请稍后再试");
        }
        int sendCount = 0;
        Object cachedSendCount = redisTemplate.opsForHash().get(key, "sendCount");
        if (cachedSendCount != null) {
            sendCount = Integer.parseInt(cachedSendCount.toString());
        }
        if (sendCount >= EMAIL_DAILY_LIMIT) {
            throw new BusinessException("今日验证码发送次数已达上限");
        }
        String code = randomNumericCode(6);
        sendEmail(dto.getEmail(), code, dto.getScene());
        redisTemplate.opsForHash().put(key, "code", code);
        redisTemplate.opsForHash().put(key, "sendCount", String.valueOf(sendCount + 1));
        redisTemplate.opsForHash().put(key, "lastSendTimestamp", String.valueOf(now));
        redisTemplate.expire(key, java.time.Duration.ofMinutes(10));
    }

    /**
     * Registers by email.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerByEmail(EmailRegisterDTO dto) {
        assertEmailCode("register", dto.getEmail(), dto.getCode());
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())) > 0) {
            throw new BusinessException(409, "用户名已存在");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getEmail, dto.getEmail())) > 0) {
            throw new BusinessException(409, "邮箱已注册");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRole("USER");
        user.setStatus("NORMAL");
        userMapper.insert(user);

        UserProfile profile = new UserProfile();
        profile.setUserId(user.getId());
        profile.setNickname(dto.getUsername());
        profile.setMbtiVisible(1);
        profile.setMbtiHistoryVisible(1);
        profile.setLikeCount(0);
        profile.setPostCount(0);
        profile.setFavoriteCount(0);
        profile.setFollowingCount(0);
        profile.setFollowerCount(0);
        userProfileMapper.insert(profile);
    }

    /**
     * Authenticates a user with password credentials.
     */
    @Override
    public LoginVO passwordLogin(PasswordLoginDTO dto) {
        String captcha = redisTemplate.opsForValue().get(CAPTCHA_PREFIX + dto.getCaptchaUuid());
        if (!StringUtils.hasText(captcha) || !captcha.equalsIgnoreCase(dto.getCaptchaCode())) {
            throw new BusinessException("图片验证码错误或已过期");
        }
        redisTemplate.delete(CAPTCHA_PREFIX + dto.getCaptchaUuid());
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getAccount())
                .or()
                .eq(User::getEmail, dto.getAccount()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("账号或密码错误");
        }
        return buildLogin(user);
    }

    /**
     * Authenticates a user with an email code.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO emailCodeLogin(EmailCodeLoginDTO dto) {
        assertEmailCode("login", dto.getEmail(), dto.getCode());
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, dto.getEmail()));
        if (user == null) {
            user = new User();
            user.setUsername("user_" + System.currentTimeMillis());
            user.setEmail(dto.getEmail());
            user.setRole("USER");
            user.setStatus("NORMAL");
            userMapper.insert(user);

            UserProfile profile = new UserProfile();
            profile.setUserId(user.getId());
            profile.setNickname(user.getUsername());
            profile.setMbtiVisible(1);
            profile.setMbtiHistoryVisible(1);
            profile.setLikeCount(0);
            profile.setPostCount(0);
            profile.setFavoriteCount(0);
            profile.setFollowingCount(0);
            profile.setFollowerCount(0);
            userProfileMapper.insert(profile);
        }
        return buildLogin(user);
    }

    /**
     * Handles the set password flow.
     */
    @Override
    public void setPassword(SetPasswordDTO dto, Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        userMapper.updateById(user);
    }

    /**
     * Returns the current authenticated user context.
     */
    @Override
    public LoginVO me(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "请先登录");
        }
        return buildLogin(user);
    }

    /**
     * Builds login.
     */
    private LoginVO buildLogin(User user) {
        if (!"NORMAL".equals(user.getStatus())) {
            throw new BusinessException(403, "账号不可用");
        }
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, user.getId()));
        String token = jwtTokenProvider.createToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginVO(token, user.getId(), user.getUsername(), profile == null ? user.getUsername() : profile.getNickname(), user.getRole(), !StringUtils.hasText(user.getPasswordHash()));
    }

    /**
     * Validates email code.
     */
    private void assertEmailCode(String scene, String email, String code) {
        String key = emailCodeKey(scene, email);
        Object value = redisTemplate.opsForHash().get(key, "code");
        String cached = value == null ? null : value.toString();
        if (!StringUtils.hasText(cached) || !cached.equals(code)) {
            throw new BusinessException("邮箱验证码错误或已过期");
        }
        redisTemplate.delete(key);
    }

    /**
     * Handles the email code key flow.
     */
    private String emailCodeKey(String scene, String email) {
        return EMAIL_CODE_PREFIX + scene + ":" + email;
    }

    /**
     * Generates random numeric code.
     */
    private String randomNumericCode(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(ThreadLocalRandom.current().nextInt(0, 10));
        }
        return builder.toString();
    }

    /**
     * Sends email.
     */
    private void sendEmail(String to, String code, String scene) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(to);
            helper.setSubject("16Lab 邮箱验证码");
            helper.setText("""
                    <div style="font-family:Arial,'Microsoft YaHei',sans-serif;line-height:1.8;color:#222">
                      <h2 style="margin:0 0 12px">16Lab 验证码</h2>
                      <p>你正在进行 %s 操作，本次验证码为：</p>
                      <div style="font-size:28px;font-weight:700;letter-spacing:6px;color:#e9546b">%s</div>
                      <p>验证码 10 分钟内有效。若非本人操作，请忽略本邮件。</p>
                    </div>
                    """.formatted(sceneLabel(scene), code), true);
            javaMailSender.send(message);
        } catch (MessagingException exception) {
            throw new BusinessException(500, "验证码邮件构建失败");
        } catch (Exception exception) {
            throw new BusinessException(500, "验证码邮件发送失败：" + exception.getMessage());
        }
    }

    /**
     * Handles the scene label flow.
     */
    private String sceneLabel(String scene) {
        return switch (scene) {
            case "register" -> "邮箱注册";
            case "login" -> "邮箱验证码登录";
            default -> "邮箱验证";
        };
    }

    /**
     * Generates captcha image.
     */
    private String generateCaptchaImage(String code) {
        int width = 120;
        int height = 42;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(new Color(248, 250, 252));
            graphics.fillRect(0, 0, width, height);
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (int i = 0; i < 12; i++) {
                graphics.setColor(new Color(random.nextInt(120, 230), random.nextInt(120, 230), random.nextInt(120, 230)));
                graphics.drawLine(random.nextInt(width), random.nextInt(height), random.nextInt(width), random.nextInt(height));
            }
            graphics.setFont(new Font("Arial", Font.BOLD, 28));
            for (int i = 0; i < code.length(); i++) {
                graphics.setColor(new Color(random.nextInt(40, 140), random.nextInt(40, 140), random.nextInt(40, 140)));
                graphics.drawString(String.valueOf(code.charAt(i)), 20 + i * 22, 30 + random.nextInt(-3, 4));
            }
            for (int i = 0; i < 40; i++) {
                graphics.setColor(new Color(random.nextInt(80, 220), random.nextInt(80, 220), random.nextInt(80, 220)));
                graphics.fillOval(random.nextInt(width), random.nextInt(height), 2, 2);
            }
        } finally {
            graphics.dispose();
        }
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", outputStream);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception exception) {
            throw new BusinessException(500, "生成图片验证码失败");
        }
    }
}
