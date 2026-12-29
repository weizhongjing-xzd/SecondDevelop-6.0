package com.newgrand.service;

/**
 * 共享服务中心 CGI accessToken 鉴权
 */
public interface SrtAccessTokenService {

    /**
     * 供业务接口请求头 X-Srt-Authorization 使用
     */
    String getAccessToken();

    /**
     * 清除本地缓存的令牌（联调或密钥变更时使用）
     */
    void clearCachedTokens();
}