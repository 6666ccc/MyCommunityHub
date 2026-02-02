package cn.lc.commonlibrary.Jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lc
 */
@Slf4j
public class JwtUtil {

    private static final String DEFAULT_SECRET_STRING = "YOUR_JWT_SECRET_KEY_MUST_BE_AT_LEAST_32_CHARS_LONG_FOR_SECURITY";
    private static final String SECRET_STRING = resolveSecret();
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));
    private static final long EXPIRATION = resolveExpirationMillis();

    private static String resolveSecret() {
        String secret = System.getProperty("jwt.secret");
        if (isBlank(secret)) {
            secret = System.getenv("JWT_SECRET");
        }
        if (isBlank(secret)) {
            secret = DEFAULT_SECRET_STRING;
        }
        if (secret.length() < 32) {
            throw new IllegalStateException("JWT secret 长度至少需要 32 个字符");
        }
        return secret;
    }

    private static long resolveExpirationMillis() {
        String millis = System.getProperty("jwt.expirationMillis");
        if (isBlank(millis)) {
            millis = System.getenv("JWT_EXPIRATION_MILLIS");
        }
        if (isBlank(millis)) {
            return 86400000L;
        }
        try {
            return Long.parseLong(millis);
        } catch (NumberFormatException e) {
            return 86400000L;
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /**
     * 生成 token (重构重点：增加 userId)
     *
     * @param userId   分布式唯一ID
     * @param username 用户名
     */
    public static String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(SECRET_KEY)
                .compact();
    }

    /**
     * 获取 Claims (增加异常记录)
     */
    private static Claims getClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("JWT 令牌已过期");
        } catch (SignatureException e) { // 使用新的 security.SignatureException
            log.error("JWT 签名校验失败 (可能是密钥不匹配或令牌被篡改)");
        } catch (MalformedJwtException e) {
            log.error("JWT 令牌结构错误");
        } catch (UnsupportedJwtException e) {
            log.error("不支持的 JWT 令牌");
        } catch (Exception e) {
            log.error("JWT 解析异常: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 从 Token 中获取 userId (新功能)
     */
    public static Long getUserId(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.get("userId", Long.class) : null;
    }

    /**
     * 从 Token 中获取用户名 (Subject)
     */
    public static String getUsername(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * 获取过期时间戳
     */
    public static Long getExpirationTimeMillis(String token) {
        Claims claims = getClaimsFromToken(token);
        return (claims != null && claims.getExpiration() != null)
                ? claims.getExpiration().getTime() : null;
    }

    /**
     * 校验 Token 是否有效
     */
    public static boolean validateToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims != null && !claims.getExpiration().before(new Date());
    }
}
