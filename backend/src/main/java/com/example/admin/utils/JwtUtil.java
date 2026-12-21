package com.example.admin.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;


//登录成功时：JwtUtil.generateToken(userId, userName) 生成 token 返回给前端
// 前端在request写拦截器 每次请求带上token
public class JwtUtil {
    //密钥
    private static final String SECRET = requireSecret();

    private static String requireSecret() {
        String secret = System.getenv("JWT_SECRET_BASE64");
        if (secret == null || secret.trim().isEmpty()) {
            throw new IllegalStateException("JWT_SECRET_BASE64 must be configured");
        }
        return secret;
    }
    // JWT 自身过期设 7 天（底线保险）：真正控制"多久不用失效"的是 Redis TTL（24h 续期）
    // 如果 JWT 也是 24h，用户连续活跃满 24h 会被自己的 JWT 过期踢下线
    private static final long EXPIRE = 7 * 24 * 60 * 60 * 1000L;

    //生成token
    public static String generateToken(Long userId, String userName) {
        //关键信息
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("userName", userName);

        Date now = new Date();
        return Jwts.builder()
        // 把 userId/userName 塞进 token
                .setClaims(claims)
                // 当前时间
                .setIssuedAt(now)
                // 过期时间
                .setExpiration(new Date(now.getTime() + EXPIRE))
                // 加密
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

   //解析token
    public static Claims parseToken(String token) {
        return Jwts.parser()
                // 用同一个密钥验证签名
                .setSigningKey(SECRET)
                //解析
                .parseClaimsJws(token)
                .getBody();
    }

    //从token取userId
    public static Long getUserId(String token) {
        Object id = parseToken(token).get("userId");
        return id == null ? null : Long.valueOf(id.toString());
    }

   //从token里取userName
    public static String getUserName(String token) {
        Object name = parseToken(token).get("userName");
        return name == null ? null : name.toString();
    }
}
