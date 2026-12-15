package com.video.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * JWT 认证全局过滤器 (Reactive Gateway)
 * order = -100 (最先执行)
 * 使用 JJWT 0.12.x API: Jwts.parser().verifyWith(key).build()
 */
@Slf4j
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret:video-stream-platform-secret-key-must-be-at-least-32-bytes-long!}")
    private String jwtSecret;

    // 白名单 - Gateway 不拦截的路径
    private static final String[] DEFAULT_WHITELIST = {
        "/api/auth/login",
        "/api/auth/register",
        "/api/auth/captcha",
        "/api/auth/refresh",
        "/actuator/health",
        "/actuator/info",
        "/actuator/prometheus",
        "/favicon.ico",
        "/error",
        "/doc.html"
    };

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 1. 白名单检查
        if (isWhitelisted(path)) {
            return chain.filter(exchange);
        }

        // 2. 提取 Authorization Header
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("[JWT] Missing or invalid Authorization header for path: {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            exchange.getResponse().getHeaders().add("X-Auth-Error", "Missing Bearer token");
            return exchange.getResponse().setComplete();
        }

        String jwt = authHeader.substring(7);

        // 3. 解析验证 JWT - JJWT 0.12.x API (verifyWith)
        try {
            SecretKey signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(jwt)
                .getPayload();

            // 4. 注入下游 Header
            ServerHttpRequest mutated = request.mutate()
                .header("X-User-Id", claims.getSubject())
                .header("X-User-Role", claims.get("role", String.class) != null ? claims.get("role", String.class) : "user")
                .header("X-User-Name", claims.get("username", String.class) != null ? claims.get("username", String.class) : "")
                .header("X-Trace-Id", exchange.getRequest().getId())
                .build();

            return chain.filter(exchange.mutate().request(mutated).build());

        } catch (Exception e) {
            log.warn("[JWT] Token validation failed for path: {}, error: {}", path, e.getMessage());
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            exchange.getResponse().getHeaders().add("X-Auth-Error", "Invalid token: " + e.getMessage());
            return exchange.getResponse().setComplete();
        }
    }

    private boolean isWhitelisted(String path) {
        for (String pattern : DEFAULT_WHITELIST) {
            if (matchPattern(pattern, path)) return true;
        }
        return false;
    }

    private boolean matchPattern(String pattern, String path) {
        String regex = pattern.replace("**", ".*").replace("*", "[^/]*");
        return Pattern.compile("^" + regex + "$").matcher(path).matches();
    }

    @Override
    public int getOrder() {
        return -100;  // 最先执行，在 RateLimitFilter (-90) 之前
    }
}
