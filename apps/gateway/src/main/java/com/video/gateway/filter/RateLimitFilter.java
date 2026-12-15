package com.video.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 全局限流过滤器 - Redis INCR 滑动窗口
 * ReactiveStringRedisTemplate (Gateway 是 Reactive, 不能用 blocking RedisTemplate!)
 *
 * order = -90 (在 JwtAuthFilter 之后执行)
 *
 * 策略:
 *   - 登录接口: QPS = 10
 *   - 普通接口: QPS = 60
 *   - Redis 挂了 → 降级放行 (不阻塞用户)
 */
@Slf4j
@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

    @Autowired
    private ReactiveStringRedisTemplate redis;  // MUST be Reactive! Gateway is reactive!

    // 阈值
    private static final int LOGIN_QPS_THRESHOLD = 10;    // 登录严格限流
    private static final int NORMAL_QPS_THRESHOLD = 60;   // 普通接口
    private static final Duration WINDOW = Duration.ofSeconds(1);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String ip = extractClientIp(request);
        String minute = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        String secondKey = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // 限流 Key
        String rateKey = "video:ratelimit:" + ip + ":" + secondKey;

        // 判断阈值
        int threshold = path.contains("/api/auth/login")
                       || path.contains("/api/auth/register")
                       ? LOGIN_QPS_THRESHOLD
                       : NORMAL_QPS_THRESHOLD;

        // Redis INCR + EXPIRE (滑动窗口计数器)
        return redis.opsForValue().increment(rateKey)
            .flatMap(count -> {
                // 首次设置过期
                if (count == 1) {
                    return redis.expire(rateKey, WINDOW).thenReturn(count);
                }
                return Mono.just(count);
            })
            .flatMap(count -> {
                if (count > threshold) {
                    log.warn("[RateLimit] IP={}, Path={}, Count={}, Threshold={} - BLOCKED", ip, path, count, threshold);
                    exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                    exchange.getResponse().getHeaders().add("Retry-After", "1");
                    exchange.getResponse().getHeaders().add("X-RateLimit-Limit", String.valueOf(threshold));
                    exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", "0");
                    return exchange.getResponse().setComplete();
                }
                // 注入限流信息 Header
                ServerHttpRequest mutated = request.mutate()
                    .header("X-RateLimit-Limit", String.valueOf(threshold))
                    .header("X-RateLimit-Remaining", String.valueOf(threshold - count))
                    .build();
                return chain.filter(exchange.mutate().request(mutated).build());
            })
            .onErrorResume(e -> {
                // Redis 异常 → 降级放行
                log.error("[RateLimit] Redis error, degrade to pass-through: {}", e.getMessage());
                return chain.filter(exchange);
            });
    }

    private String extractClientIp(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getHeaders().getFirst("X-Real-IP");
        }
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddress() != null
                 ? request.getRemoteAddress().getAddress().getHostAddress()
                 : "unknown";
        }
        // 处理多级代理
        if (ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @Override
    public int getOrder() {
        return -90;  // 在 JwtAuthFilter (-100) 之后执行
    }
}
