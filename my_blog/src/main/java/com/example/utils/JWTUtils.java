package com.example.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import java.util.Date;
import java.util.Map;

import static com.example.model.constant.JWTConstant.EXPIRATION_TIME;
import static com.example.model.constant.JWTConstant.SECRET_KEY;

public class JWTUtils {
    /**
     * 生成 JWT 令牌
     */
    public static String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY) // 使用安全密钥
                .compact();
    }

    /**
     * 解析 JWT 令牌
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(SECRET_KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
