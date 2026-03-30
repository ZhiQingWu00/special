package com.example.volunteer.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类，用于生成和验证JWT令牌
 */
@Component
public class JwtUtils {

    public static final String CHANNEL_WEB = "WEB";
    public static final String CHANNEL_MINIAPP = "MINIAPP";

    // JWT密钥，用于签名
    private final SecretKey secretKey;

    // JWT过期时间，单位毫秒
    private final long expirationTime;

    // 通过构造函数注入配置
    public JwtUtils(@Value("${jwt.secret:defaultSecretKeyForDevelopmentOnly123456789012345678901234567890}") String secret,
                   @Value("${jwt.expiration:3600000}") long expiration) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationTime = expiration;
    }

    /**
     * 生成JWT令牌
     * @param subject 主题（可以是openid或用户名）
     * @return JWT令牌
     */
    public String generateToken(String subject) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("subject", subject);
        
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(secretKey)
                .compact();
    }
    
    /**
     * 生成包含用户ID的JWT令牌
     * @param subject 主题（可以是openid或用户名）
     * @param userId 用户ID
     * @return JWT令牌
     */
    public String generateToken(String subject, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("subject", subject);
        claims.put("userId", userId);
        
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 生成包含用户ID和登录渠道的JWT令牌
     * @param subject 主题（可以是openid或用户名）
     * @param userId 用户ID
     * @param loginChannel 登录渠道（WEB/MINIAPP）
     * @return JWT令牌
     */
    public String generateToken(String subject, Long userId, String loginChannel) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("subject", subject);
        claims.put("userId", userId);
        claims.put("loginChannel", loginChannel);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(secretKey)
                .compact();
    }
    
    /**
     * 从JWT令牌中获取用户ID
     * @param token JWT令牌
     * @return 用户ID
     */
    public Long getUserIdFromToken(String token) {
        return getClaimsFromToken(token).get("userId", Long.class);
    }

    /**
     * 从JWT令牌中获取登录渠道
     * @param token JWT令牌
     * @return 登录渠道（WEB/MINIAPP）
     */
    public String getLoginChannelFromToken(String token) {
        String loginChannel = getClaimsFromToken(token).get("loginChannel", String.class);
        return loginChannel == null ? "" : loginChannel;
    }

    /**
     * 从JWT令牌中获取claims
     * @param token JWT令牌
     * @return claims
     */
    public Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从JWT令牌中获取主题（可以是openid或用户名）
     * @param token JWT令牌
     * @return 主题
     */
    public String getSubjectFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }
    
    /**
     * 从JWT令牌中获取openid（兼容旧版本）
     * @param token JWT令牌
     * @return openid
     */
    public String getOpenidFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * 验证JWT令牌是否过期
     * @param token JWT令牌
     * @return 是否过期
     */
    public boolean isTokenExpired(String token) {
        Date expiration = getClaimsFromToken(token).getExpiration();
        return expiration.before(new Date());
    }

    /**
     * 验证JWT令牌是否有效
     * @param token JWT令牌
     * @param subject 主题（可以是openid或用户名）
     * @return 是否有效
     */
    public boolean validateToken(String token, String subject) {
        try {
            Claims claims = getClaimsFromToken(token);
            String tokenSubject = claims.getSubject();
            return (tokenSubject.equals(subject) && !isTokenExpired(token));
        } catch (Exception e) {
            return false;
        }
    }
}