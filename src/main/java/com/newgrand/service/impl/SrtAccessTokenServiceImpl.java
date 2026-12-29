package com.newgrand.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.config.SrtCgiProperties;
import com.newgrand.domain.model.srt.SrtTokenData;
import com.newgrand.service.SrtAccessTokenService;
import com.newgrand.utils.srt.SrtCgiSignUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SrtAccessTokenServiceImpl implements SrtAccessTokenService {

    private static final MediaType JSON_MEDIA = MediaType.parse("application/json; charset=utf-8");
    private static final ZoneId BEIJING = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter TIMESTAMP_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SrtCgiProperties properties;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    private volatile String accessToken;
    private volatile long accessTokenExpireAtMs;
    private volatile String refreshToken;
    private volatile long refreshTokenExpireAtMs;

    private final Object tokenLock = new Object();

    @Override
    public String getAccessToken() {
        validateConfig();
        if (isAccessTokenValid()) {
            log.debug("[CGI Token] 使用内存缓存");
            return accessToken;
        }
        synchronized (tokenLock) {
            if (isAccessTokenValid()) {
                log.debug("[CGI Token] 使用内存缓存");
                return accessToken;
            }
            log.info("[CGI Token] 缓存无效，准备 refresh 或全量获取");
            if (isRefreshTokenValid()) {
                try {
                    refreshAccessToken();
                    if (isAccessTokenValid()) {
                        return accessToken;
                    }
                } catch (Exception e) {
                    log.warn("[CGI Token] 刷新失败，将全量获取: {}", e.getMessage(), e);
                }
            }
            fetchAccessToken();
            if (!isAccessTokenValid()) {
                log.error("[CGI Token] 全量获取后仍无效");
                throw new RuntimeException("获取 CGI accessToken 失败");
            }
            return accessToken;
        }
    }

    @Override
    public void clearCachedTokens() {
        synchronized (tokenLock) {
            accessToken = null;
            accessTokenExpireAtMs = 0;
            refreshToken = null;
            refreshTokenExpireAtMs = 0;
        }
    }

    private void fetchAccessToken() {
        String timestamp = currentTimestamp();
        JSONObject body = new JSONObject();
        body.put("appKey", properties.getAppKey());
        body.put("timestamp", timestamp);
        body.put("sign", SrtCgiSignUtil.signForAccessToken(
                properties.getAppKey(), timestamp, properties.getAppSecret()));
        String url = joinUrl(properties.getBaseUrl(), properties.getAccessTokenPath());
        String json = body.toJSONString();
        log.info("[CGI Token] 全量获取 POST {} 请求体={}", url, json);
        String raw = postJson(url, json);
        applyTokenResponse(raw, "获取 accessToken");
    }

    private void refreshAccessToken() {
        String timestamp = currentTimestamp();
        JSONObject body = new JSONObject();
        body.put("appKey", properties.getAppKey());
        body.put("timestamp", timestamp);
        body.put("refreshToken", refreshToken);
        body.put("sign", SrtCgiSignUtil.signForRefreshToken(
                properties.getAppKey(), refreshToken, timestamp, properties.getAppSecret()));
        String url = joinUrl(properties.getBaseUrl(), properties.getRefreshTokenPath());
        String json = body.toJSONString();
        log.info("[CGI Token] 刷新 POST {} 请求体={}", url, json);
        String raw = postJson(url, json);
        applyTokenResponse(raw, "刷新 accessToken");
    }

    private void applyTokenResponse(String raw, String action) {
        JSONObject root = JSON.parseObject(raw);
        Integer code = root.getInteger("code");
        if (code == null || code != 200) {
            log.error("[CGI Token] {} 业务失败 code={}, body={}", action, code, abbreviate(raw));
            throw new RuntimeException(action + "失败：" + raw);
        }
        SrtTokenData data = root.getObject("data", SrtTokenData.class);
        if (data == null || StringUtils.isBlank(data.getAccessToken())) {
            log.error("[CGI Token] {} 未返回 accessToken, body={}", action, abbreviate(raw));
            throw new RuntimeException(action + "失败，未返回 accessToken：" + raw);
        }
        long now = System.currentTimeMillis();
        int accessSeconds = data.getExpiresIn() != null ? data.getExpiresIn() : 86400;
        int refreshSeconds = data.getRefreshTokenExpiresIn() != null ? data.getRefreshTokenExpiresIn() : 604800;
        int buffer = Math.max(0, properties.getAccessTokenRefreshBufferSeconds());

        accessToken = data.getAccessToken();
        accessTokenExpireAtMs = now + (accessSeconds - buffer) * 1000L;
        if (StringUtils.isNotBlank(data.getRefreshToken())) {
            refreshToken = data.getRefreshToken();
            refreshTokenExpireAtMs = now + refreshSeconds * 1000L;
        }
        log.info("[CGI Token] {} 成功，约 {} 秒内有效（预留缓冲 {} 秒）",
                action, accessSeconds, buffer);
    }

    private String postJson(String url, String json) {
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(json, JSON_MEDIA))
                .addHeader("Content-Type", "application/json")
                .build();
        long startMs = System.currentTimeMillis();
        try (Response response = httpClient.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            long costMs = System.currentTimeMillis() - startMs;
            if (!response.isSuccessful()) {
                log.error("[CGI Token] HTTP {} url={}, costMs={}, body={}",
                        response.code(), url, costMs, abbreviate(body));
                throw new RuntimeException("HTTP " + response.code() + "：" + body);
            }
            log.info("[CGI Token] HTTP OK url={}, costMs={}, responseBytes={}", url, costMs, body.length());
            return body;
        } catch (IOException e) {
            long costMs = System.currentTimeMillis() - startMs;
            log.error("[CGI Token] IO 异常 url={}, costMs={}, msg={}", url, costMs, e.getMessage(), e);
            throw new RuntimeException("请求 CGI 失败：" + e.getMessage(), e);
        }
    }

    private static String abbreviate(String text) {
        if (text == null || text.length() <= 800) {
            return text;
        }
        return text.substring(0, 800) + "...";
    }

    private boolean isAccessTokenValid() {
        return StringUtils.isNotBlank(accessToken) && System.currentTimeMillis() < accessTokenExpireAtMs;
    }

    private boolean isRefreshTokenValid() {
        return StringUtils.isNotBlank(refreshToken) && System.currentTimeMillis() < refreshTokenExpireAtMs;
    }

    private static String currentTimestamp() {
        return ZonedDateTime.now(BEIJING).format(TIMESTAMP_FMT);
    }

    private static String joinUrl(String baseUrl, String path) {
        String base = StringUtils.removeEnd(StringUtils.trimToEmpty(baseUrl), "/");
        String p = StringUtils.prependIfMissing(path, "/");
        return base + p;
    }

    private void validateConfig() {
        if (StringUtils.isBlank(properties.getBaseUrl())) {
            throw new IllegalStateException("未配置 srt.cgi.base-url");
        }
        if (StringUtils.isBlank(properties.getAppKey())) {
            throw new IllegalStateException("未配置 srt.cgi.app-key");
        }
        if (StringUtils.isBlank(properties.getAppSecret())) {
            throw new IllegalStateException("未配置 srt.cgi.app-secret");
        }
    }
}