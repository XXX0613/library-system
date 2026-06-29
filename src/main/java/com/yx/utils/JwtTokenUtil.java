package com.yx.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Token 工具类
 * 负责 Token 的生成、解析、刷新、过期校验
 */
@Slf4j
@Component
public class JwtTokenUtil {

    @Value("${jwt.secret:library-system-default-secret-key-2024-min-length-32}")
    private String secret;

    @Value("${jwt.access-token-expiration:7200}")
    private Long accessTokenExpiration;  // 默认2小时（秒）

    @Value("${jwt.refresh-token-expiration:604800}")
    private Long refreshTokenExpiration;  // 默认7天（秒）

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        // JJWT 要求密钥长度至少256位（32字节），不足则用HMAC-SHA256
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成 Access Token
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param userType 用户类型: admin / reader
     * @return JWT Token 字符串
     */
    public String generateAccessToken(Long userId, String username, String userType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("userType", userType);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpiration * 1000))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 生成 Refresh Token（用于续期）
     */
    public String generateRefreshToken(Long userId, String username, String userType) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("userType", userType);
        claims.put("type", "refresh");

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpiration * 1000))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 从 Token 中解析 Claims
     *
     * @param token JWT Token
     * @return Claims 对象，解析失败返回 null
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("JWT Token 已过期: {}", e.getMessage());
            return null;
        } catch (UnsupportedJwtException e) {
            log.warn("不支持的 JWT Token: {}", e.getMessage());
            return null;
        } catch (MalformedJwtException e) {
            log.warn("JWT Token 格式错误: {}", e.getMessage());
            return null;
        } catch (SignatureException e) {
            log.warn("JWT Token 签名无效: {}", e.getMessage());
            return null;
        } catch (IllegalArgumentException e) {
            log.warn("JWT Token 为空: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 Token 中获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims != null && claims.get("userId") != null) {
            return Long.valueOf(claims.get("userId").toString());
        }
        return null;
    }

    /**
     * 从 Token 中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            return claims.getSubject();
        }
        return null;
    }

    /**
     * 从 Token 中获取用户类型 (admin / reader)
     */
    public String getUserTypeFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims != null && claims.get("userType") != null) {
            return claims.get("userType").toString();
        }
        return null;
    }

    /**
     * 检查 Token 是否已过期
     *
     * @param token JWT Token
     * @return true=已过期, false=未过期
     */
    public boolean isTokenExpired(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return true;
        }
        Date expiration = claims.getExpiration();
        return expiration == null || expiration.before(new Date());
    }

    /**
     * 检查 Token 是否有效
     */
    public boolean validateToken(String token) {
        return parseToken(token) != null && !isTokenExpired(token);
    }

    /**
     * 使用 Refresh Token 刷新 Access Token
     *
     * @param refreshToken Refresh Token
     * @return 新的 Access Token，验证失败返回 null
     */
    public String refreshAccessToken(String refreshToken) {
        Claims claims = parseToken(refreshToken);
        if (claims == null) {
            return null;
        }
        // 确认是 refresh token
        if (!"refresh".equals(claims.get("type"))) {
            log.warn("非法的 Refresh Token 类型");
            return null;
        }
        Long userId = claims.get("userId") != null ? Long.valueOf(claims.get("userId").toString()) : null;
        String username = claims.getSubject();
        String userType = claims.get("userType") != null ? claims.get("userType").toString() : null;

        if (userId == null || username == null || userType == null) {
            log.warn("Refresh Token 中缺少必要信息");
            return null;
        }

        return generateAccessToken(userId, username, userType);
    }
}