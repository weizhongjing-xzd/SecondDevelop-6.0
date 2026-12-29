package com.newgrand.service.impl;

import com.newgrand.config.SrtCgiProperties;
import com.newgrand.service.SrtAccessTokenService;
import com.newgrand.service.SrtCgiApiClient;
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
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SrtCgiApiClientImpl implements SrtCgiApiClient {

    private static final MediaType JSON_MEDIA = MediaType.parse("application/json; charset=utf-8");

    private final SrtCgiProperties properties;
    private final SrtAccessTokenService accessTokenService;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .build();

    private static final int LOG_BODY_MAX = 4000;

    @Override
    public String postJson(String path, String jsonBody) {
        long tokenStartMs = System.currentTimeMillis();
        String token = accessTokenService.getAccessToken();
        long tokenCostMs = System.currentTimeMillis() - tokenStartMs;
        String url = joinUrl(properties.getBaseUrl(), path);
        int reqLen = jsonBody != null ? jsonBody.length() : 0;
        log.info("[CGI] POST path={}, tokenMs={}, url={}, requestBytes={}, body={}",
                path, tokenCostMs, url, reqLen, jsonBody != null ? jsonBody : "");
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(jsonBody, JSON_MEDIA))
                .addHeader("Content-Type", "application/json")
                .addHeader("X-Srt-Authorization", token)
                .build();
        long startMs = System.currentTimeMillis();
        try (Response response = httpClient.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            long costMs = System.currentTimeMillis() - startMs;
            if (!response.isSuccessful()) {
                log.error("[CGI] HTTP {} url={}, costMs={}, response={}", response.code(), url, costMs, abbreviate(body));
                throw new RuntimeException("CGI HTTP " + response.code() + "：" + body);
            }
            log.info("[CGI] OK url={}, costMs={}, responseBytes={}, body={}", url, costMs, body.length(), abbreviate(body));
            return body;
        } catch (IOException e) {
            log.error("[CGI] IO异常 url={}, costMs={}, msg={}", url, System.currentTimeMillis() - startMs, e.getMessage());
            throw new RuntimeException("CGI 请求失败：" + e.getMessage(), e);
        }
    }

    private static String abbreviate(String text) {
        if (text == null) {
            return "";
        }
        if (text.length() <= LOG_BODY_MAX) {
            return text;
        }
        return text.substring(0, LOG_BODY_MAX) + "...(truncated,total=" + text.length() + ")";
    }

    private static String joinUrl(String baseUrl, String path) {
        String base = StringUtils.removeEnd(StringUtils.trimToEmpty(baseUrl), "/");
        String p = StringUtils.prependIfMissing(path, "/");
        return base + p;
    }
}