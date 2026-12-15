package com.video.auth.service;

import com.video.core.result.Result;

/**
 * auth-service: JWT 双Token + 风控5次锁30min
 */
public interface AuthService {

    // 登录 (JWT access + refresh)
    Result<LoginResp> login(LoginReq req);

    // 注册
    Result<Void> register(RegisterReq req);

    // 刷新 Token
    Result<RefreshResp> refreshToken(String refreshToken);

    // 注销
    Result<Void> logout(String token);

    // 风控检查 (5次失败锁30min)
    boolean isLocked(String username, String ip);

    // 记录登录尝试
    void recordAttempt(String username, String ip, boolean success);

    class LoginReq {
        private String zhanghao;
        private String mima;
        private String ip;
        public String getZhanghao() { return zhanghao; }
        public void setZhanghao(String v) { zhanghao = v; }
        public String getMima() { return mima; }
        public void setMima(String v) { mima = v; }
        public String getIp() { return ip; }
        public void setIp(String v) { ip = v; }
    }
    class LoginResp {
        private String accessToken;
        private String refreshToken;
        private Long expiresIn;
        private String tokenType;
        private Long userId;
        private String username;
        private String role;
        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String v) { accessToken = v; }
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String v) { refreshToken = v; }
        public Long getExpiresIn() { return expiresIn; }
        public void setExpiresIn(Long v) { expiresIn = v; }
        public String getTokenType() { return tokenType; }
        public void setTokenType(String v) { tokenType = v; }
        public Long getUserId() { return userId; }
        public void setUserId(Long v) { userId = v; }
        public String getUsername() { return username; }
        public void setUsername(String v) { username = v; }
        public String getRole() { return role; }
        public void setRole(String v) { role = v; }
    }
    class RefreshResp {
        private String accessToken;
        private Long expiresIn;
        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String v) { accessToken = v; }
        public Long getExpiresIn() { return expiresIn; }
        public void setExpiresIn(Long v) { expiresIn = v; }
    }
    class RegisterReq {
        private String zhanghao;
        private String mima;
        private String xingming;
        private String xingbie;
        private String shouji;
        private String youxiang;
        public String getZhanghao() { return zhanghao; }
        public void setZhanghao(String v) { zhanghao = v; }
        public String getMima() { return mima; }
        public void setMima(String v) { mima = v; }
        public String getXingming() { return xingming; }
        public void setXingming(String v) { xingming = v; }
        public String getXingbie() { return xingbie; }
        public void setXingbie(String v) { xingbie = v; }
        public String getShouji() { return shouji; }
        public void setShouji(String v) { shouji = v; }
        public String getYouxiang() { return youxiang; }
        public void setYouxiang(String v) { youxiang = v; }
    }
}
