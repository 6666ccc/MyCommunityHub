package cn.lc.gateway.Jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * @author lc
 */
@Slf4j
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // 建议：后期通过 @Value("${jwt.secret}") 从 Nacos 获取
    // 注意：JWT 密钥长度至少需要 32 个字符 (256 bits) 以确保安全
    private static final String SECRET_STRING = "YOUR_JWT_SECRET_KEY_MUST_BE_AT_LEAST_32_CHARS_LONG_FOR_SECURITY";
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    private static final List<String> WHITE_LIST = Arrays.asList(
            "/auth/register",
            "/auth/login",
            "/auth/captcha",
            "/post/test",
            "/post/list",
            "/post/postdetail",
            "/search"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (isSwaggerPath(path) || WHITE_LIST.stream().anyMatch(path::startsWith)) {
            return chain.filter(exchange);
        }

        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            return unauthorized(exchange, "未登录或Token格式错误");
        }

        String jwtToken = token.substring(7);

        try {
            // 1. 黑名单校验
            String blacklistKey = "jwt:blacklist:" + jwtToken;
            if (stringRedisTemplate.hasKey(blacklistKey)) {
                return unauthorized(exchange, "登录已失效，请重新登录");
            }

            // 2. 解析 Token
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(SECRET_KEY)
                    .build()
                    .parseClaimsJws(jwtToken)
                    .getBody();

            // 3. 【重构点】安全提取 userId
            String userId = String.valueOf(claims.get("userId"));
            String username = claims.getSubject();

            if (userId == null || "null".equals(userId)) {
                return unauthorized(exchange, "Token 无效：缺少用户信息");
            }

            // 4. 增强 Header 透传给下游服务
            ServerHttpRequest newRequest = exchange.getRequest().mutate()
                    .header("userId", userId)
                    .header("username", username)
                    .build();

            log.debug("用户验证成功: userId={}, path={}", userId, path);
            return chain.filter(exchange.mutate().request(newRequest).build());

        } catch (ExpiredJwtException e) {
            return unauthorized(exchange, "登录已过期，请重新登录");
        } catch (SignatureException | io.jsonwebtoken.MalformedJwtException e) {
            return unauthorized(exchange, "签名验证失败，Token 非法");
        } catch (Exception e) {
            log.error("网关鉴权异常: ", e);
            return unauthorized(exchange, "系统认证繁忙");
        }
    }

    private boolean isSwaggerPath(String path) {
        return path.contains("/v3/api-docs") || path.contains("/doc.html") ||
                path.contains("/webjars") || path.contains("/swagger-ui");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        // 统一 Result 风格：code=401 代表未授权
        String errorJson = String.format("{\"code\":401,\"msg\":\"%s\",\"data\":null}", msg);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(errorJson.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}