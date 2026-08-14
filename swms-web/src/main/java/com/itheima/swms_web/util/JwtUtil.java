package com.itheima.swms_web.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

import jakarta.servlet.http.HttpServletRequest;

/**
 * JWT工具类：生成、解析、验证token
 */
public class JwtUtil {

    private JwtUtil() {}

    // ===================== 密钥配置 =====================
    // HS256要求密钥至少256位（32字节），实际项目应放到配置文件中
    private static final String SECRET = "swms-web-jwt-secret-key-2025-must-be-at-least-32-bytes-long";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes());

    // token有效期：24小时（单位毫秒）
    private static final long EXPIRATION = 24 * 60 * 60 * 1000L;

    // ===================== 生成token =====================
    /**
     * 生成JWT token
     * @param userId 用户ID
     * @param role   角色（student / teacher / admin）
     * @return token字符串
     */
    public static String generateToken(Integer userId, String role) {
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(KEY)
                .compact();
    }

    // ===================== 解析token =====================
    /**
     * 解析JWT token，失败返回null
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            return null;
        }
    }

    // ===================== 从token中取数据 =====================
    /**
     * 从token中获取用户ID
     */
    public static Integer getUserId(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        try {
            return Integer.parseInt(claims.getSubject());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 从token中获取角色
     */
    public static String getRole(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        return claims.get("role", String.class);
    }

    /**
     * 从token中获取学号，类型是varchar
     */
    public static String getUserIdStr(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        return claims.get("userId", String.class);
    }
    
    // ===================== 验证token =====================
    /**
     * 验证token是否有效
     */
    public static boolean validateToken(String token) {
        return parseToken(token) != null;
    }

    // ===================== 从请求头提取token =====================
    /**
     * 从Authorization请求头中提取token（格式：Bearer xxx）
     * @return token字符串，没有则返回null
     */
    public static String extractToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return null;
    }

    /**
     * 从当前请求中获取用户ID（自动从Authorization头提取并解析）
     * @return 用户ID，未登录或token无效返回null
     */
    public static Integer getCurrentUserId(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) return null;
        return getUserId(token);
    }

    /**
     * 从当前请求中获取角色
     */
    public static String getCurrentRole(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) return null;
        return getRole(token);
    }

    /**
     * 从当前请求中获取学号，类型是varchar
     */
    public static String getCurrentUserIdStr(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) return null;
        return getUserIdStr(token);
    }
}
