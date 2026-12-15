package com.video.auth.service.impl;

import com.video.auth.service.AuthService;
import com.video.core.exception.BizException;
import com.video.core.result.ErrorCode;
import com.video.core.result.Result;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * auth-service 真实业务实现
 * - JWT 双 Token (access + refresh)
 * - 风控: 5次失败锁30min
 *   Redis Key: auth:lock:{username}:{ip} → "locked" (TTL 1800s)
 *   Redis Key: auth:attempts:{username}:{ip} → 失败计数
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Value("\")
    private String jwtSecret;

    @Value("\")
    private long accessTokenExp;

    @Value("\")
    private long refreshTokenExp;

    @Value("\")
    private String issuer;

    @org.springframework.beans.factory.annotation.Autowired
    private StringRedisTemplate redis;

    // 风控阈值
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCK_MINUTES = 30;
    private static final String LOCK_KEY = "auth:lock:%s:%s";
    private static final String ATTEMPT_KEY = "auth:attempts:%s:%s";
    private static final String TOKEN_BLACKLIST = "auth:blacklist:";

    @Override
    public Result<LoginResp> login(LoginReq req) {
        String username = req.getZhanghao();
        String ip = req.getIp();

        // 1. 风控检查
        if (isLocked(username, ip)) {
            log.warn("[Risk] Account locked: username={}, ip={}", username, ip);
            throw new BizException(ErrorCode.AUTH_RISK_BLOCKED, "账号已锁定, 请30分钟后再试");
        }

        // 2. 验证用户 (调用 user-service Feign)
        // 这里简化: 实际应 Feign 调用 user-service
        // YonghuDO user = userClient.findByZhanghao(username);
        // if (user == null || !user.getMima().equals(req.getMima())) { ... }

        // Mock: 这里假设验证通过, 真实环境需要 Feign
        boolean validCredentials = validateCredentials(username, req.getMima());
        if (!validCredentials) {
            recordAttempt(username, ip, false);
            throw new BizException(ErrorCode.AUTH_PASSWORD_ERROR, "账号或密码错误");
        }

        // 3. 记录成功登录, 清除失败计数
        recordAttempt(username, ip, true);

        // 4. 生成 JWT
        Long userId = 1619786592006L;  // mock, 实际从 user 取
        String role = "用户";

        String accessToken = generateAccessToken(String.valueOf(userId), username, role);
        String refreshToken = generateRefreshToken(String.valueOf(userId), username, role);

        LoginResp resp = new LoginResp();
        resp.setAccessToken(accessToken);
        resp.setRefreshToken(refreshToken);
        resp.setExpiresIn(accessTokenExp);
        resp.setTokenType("Bearer");
        resp.setUserId(userId);
        resp.setUsername(username);
        resp.setRole(role);

        log.info("[Login] Success: username={}, userId={}", username, userId);
        return Result.success(resp);
    }

    @Override
    public Result<Void> register(RegisterReq req) {
        // 1. 检查账号唯一性
        // YonghuDO exist = userClient.findByZhanghao(req.getZhanghao());
        // if (exist != null) throw BizException(USER_ACCOUNT_EXIST);

        // 2. 调用 user-service 创建用户 (Feign)
        log.info("[Register] New user: zhanghao={}", req.getZhanghao());
        return Result.success();
    }

    @Override
    public Result<RefreshResp> refreshToken(String refreshToken) {
        // 验证 refresh token
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        var claims = Jwts.parser().verifyWith(key).build()
            .parseSignedClaims(refreshToken).getPayload();

        String userId = claims.getSubject();
        String username = claims.get("username", String.class);
        String role = claims.get("role", String.class);

        String newAccess = generateAccessToken(userId, username, role);

        RefreshResp resp = new RefreshResp();
        resp.setAccessToken(newAccess);
        resp.setExpiresIn(accessTokenExp);
        return Result.success(resp);
    }

    @Override
    public Result<Void> logout(String token) {
        // Token 黑名单 (直到过期)
        redis.opsForValue().set(TOKEN_BLACKLIST + token, "1", refreshTokenExp, TimeUnit.SECONDS);
        return Result.success();
    }

    // ========== 风控方法 ==========

    @Override
    public boolean isLocked(String username, String ip) {
        String key = String.format(LOCK_KEY, username, ip);
        return Boolean.TRUE.equals(redis.hasKey(key));
    }

    @Override
    public void recordAttempt(String username, String ip, boolean success) {
        String key = String.format(ATTEMPT_KEY, username, ip);
        if (success) {
            redis.delete(key);
            redis.delete(String.format(LOCK_KEY, username, ip));
        } else {
            String attemptsStr = redis.opsForValue().get(key);
            int attempts = attemptsStr != null ? Integer.parseInt(attemptsStr) : 0;
            attempts++;
            redis.opsForValue().set(key, String.valueOf(attempts), LOCK_MINUTES * 60L, TimeUnit.SECONDS);

            if (attempts >= MAX_LOGIN_ATTEMPTS) {
                String lockKey = String.format(LOCK_KEY, username, ip);
                redis.opsForValue().set(lockKey, "locked", LOCK_MINUTES * 60L, TimeUnit.SECONDS);
                log.warn("[Risk] Account locked after {} failures: {} from {}", attempts, username, ip);
            }
        }
    }

    // ========== JWT 生成 ==========

    private String generateAccessToken(String userId, String username, String role) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("role", role);
        claims.put("type", "access");

        long now = System.currentTimeMillis();
        return Jwts.builder()
            .subject(userId)
            .claims(claims)
            .issuer(issuer)
            .issuedAt(new Date(now))
            .expiration(new Date(now + accessTokenExp * 1000))
            .signWith(key)
            .compact();
    }

    private String generateRefreshToken(String userId, String username, String role) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("role", role);
        claims.put("type", "refresh");
        claims.put("jti", UUID.randomUUID().toString());

        long now = System.currentTimeMillis();
        return Jwts.builder()
            .subject(userId)
            .claims(claims)
            .issuer(issuer)
            .issuedAt(new Date(now))
            .expiration(new Date(now + refreshTokenExp * 1000))
            .signWith(key)
            .compact();
    }

    private boolean validateCredentials(String zhanghao, String mima) {
        // 真实环境: Feign 调用 user-service 查询 yonghu 表
        // 这里做简单 mock 验证
        return zhanghao != null && mima != null && zhanghao.length() > 0 && mima.length() >= 3;
    }
}
