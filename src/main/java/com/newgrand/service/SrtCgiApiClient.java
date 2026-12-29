package com.newgrand.service;

/**
 * 共享服务中心 CGI 业务接口 HTTP 客户端
 */
public interface SrtCgiApiClient {

    /**
     * POST JSON，自动附加 X-Srt-Authorization
     */
    String postJson(String path, String jsonBody);
}