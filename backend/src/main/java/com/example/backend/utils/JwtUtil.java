package com.example.backend.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT 工具类
 * 用于生成和解析 JWT Token
 */
@Component
public class JwtUtil {

    /**
     * JWT 签名密钥，从 application.yml 中读取
     */
    @Value("${jwt.secret}")
    private String secret;

    /**
     * Token 过期时间（毫秒），从 application.yml 中读取
     */
    @Value("${jwt.expire}")
    private Long expire;

    /**
     * 根据用户ID生成 JWT Token
     * @param userId 用户ID
     * @return 签名字符串
     */
    public String generateToken(Long userId) {
        return JWT.create()
                .withClaim("userId", userId)                              // 将 userId 存入 Token
                .withExpiresAt(new Date(System.currentTimeMillis() + expire)) // 设置过期时间
                .sign(Algorithm.HMAC256(secret));                         // 使用 HMAC256 算法签名
    }

    /**
     * 从 Token 中解析出用户ID
     * @param token JWT Token
     * @return 用户ID，解析失败返回 null
     */
    public Long getUserIdFromToken(String token) {
        try {
            return JWT.require(Algorithm.HMAC256(secret))
                    .build()
                    .verify(token)
                    .getClaim("userId")
                    .asLong();
        } catch (Exception e) {
            // Token 过期、签名不匹配、格式错误等都会进入这里
            return null;
        }
    }
}