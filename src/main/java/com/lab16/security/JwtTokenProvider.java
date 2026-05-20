package com.lab16.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * JWT 令牌相关的安全组件。
 */
@Component
public class JwtTokenProvider {

    private static final int MIN_HS256_KEY_BYTES = 32;

    private final SecretKey key;
    private final long expireSeconds;

    public JwtTokenProvider(
            @Value("${lab16.jwt.secret}") String secret,
            @Value("${lab16.jwt.expire-seconds}") long expireSeconds) {
        byte[] secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < MIN_HS256_KEY_BYTES) {
            throw new IllegalStateException(
                    "JWT secret must be at least 32 bytes for HS256. "
                            + "Please update lab16.jwt.secret or LAB16_JWT_SECRET.");
        }
        this.key = Keys.hmacShaKeyFor(secretBytes);
        this.expireSeconds = expireSeconds;
    }

    /**
     * 创建 JWT 令牌。
     */
    public String createToken(Long userId, String username, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expireSeconds)))
                .signWith(key)
                .compact();
    }

    /**
     * 解析 JWT 令牌。
     */
    public LoginUser parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        String role = claims.get("role", String.class);
        return new LoginUser(userId, username, role);
    }
}
