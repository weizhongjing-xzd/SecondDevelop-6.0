package com.newgrand.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.config.JgWiseHrProperties;
import com.newgrand.service.JgWiseHrClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class JgWiseHrClientImpl implements JgWiseHrClient {

    private final JgWiseHrProperties properties;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    @Override
    public JSONArray fetchPersonInfoPage(int pageNumber, int pageSize) {
        return fetchPage(properties.getFindAllPersonInfoPath(), pageNumber, pageSize, null);
    }

    @Override
    public JSONArray fetchAllByJtUserId(String apiPath, String jtUserId) {
        log.info("[Wise-HR] 子接口拉全量开始 path={}, jtUserId={}", apiPath, jtUserId);
        JSONArray all = new JSONArray();
        int pageNumber = 0;
        int pageSize = properties.getPageSize() > 0 ? properties.getPageSize() : 10;
        while (true) {
            JSONArray page = fetchPage(apiPath, pageNumber, pageSize, jtUserId);
            if (page.isEmpty()) {
                break;
            }
            all.addAll(page);
            if (page.size() < pageSize) {
                break;
            }
            pageNumber++;
        }
        log.info("[Wise-HR] 子接口拉全量完成 path={}, jtUserId={}, rows={}", apiPath, jtUserId, all.size());
        return all;
    }

    private JSONArray fetchPage(String apiPath, int pageNumber, int pageSize, String jtUserId) {
        String baseUrl = StringUtils.trimToEmpty(properties.getBaseUrl());
        String path = StringUtils.prependIfMissing(StringUtils.trimToEmpty(apiPath), "/");
        if (StringUtils.isBlank(baseUrl)) {
            throw new RuntimeException("未配置 jg.wise-hr.base-url");
        }
        if (StringUtils.isBlank(properties.getAuthorization())) {
            throw new RuntimeException("未配置 jg.wise-hr.authorization");
        }
        HttpUrl.Builder builder = HttpUrl.parse(StringUtils.removeEnd(baseUrl, "/") + path).newBuilder()
                .addQueryParameter("page", String.valueOf(pageNumber))
                .addQueryParameter("size", String.valueOf(pageSize));
        if (StringUtils.isNotBlank(jtUserId)) {
            builder.addQueryParameter("jtUserId", jtUserId.trim());
        }
        HttpUrl url = builder.build();
        log.info("[Wise-HR] GET path={}, page={}, size={}, jtUserId={}, url={}",
                apiPath, pageNumber, pageSize, jtUserId, url);
        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("Authorization", properties.getAuthorization())
                .build();
        long start = System.currentTimeMillis();
        try (Response response = httpClient.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            long cost = System.currentTimeMillis() - start;
            if (!response.isSuccessful()) {
                log.error("[Wise-HR] HTTP {} costMs={}, body={}", response.code(), cost, abbreviate(body));
                throw new RuntimeException("Wise-HR HTTP " + response.code() + "：" + abbreviate(body));
            }
            log.info("[Wise-HR] 响应 path={}, page={}, size={}, jtUserId={}, costMs={}, responseBytes={}, body={}",
                    apiPath, pageNumber, pageSize, jtUserId, cost, body.length(), bodyForLog(body));
            JSONArray data = parseDataArray(body);
            log.info("[Wise-HR] OK path={}, dataRows={}", apiPath, data.size());
            return data;
        } catch (IOException e) {
            log.error("[Wise-HR] IO 异常 path={}, jtUserId={}, costMs={}, msg={}",
                    apiPath, jtUserId, System.currentTimeMillis() - start, e.getMessage(), e);
            throw new RuntimeException("Wise-HR 请求失败：" + e.getMessage(), e);
        }
    }

    private JSONArray parseDataArray(String body) {
        if (StringUtils.isBlank(body)) {
            throw new RuntimeException("Wise-HR 返回为空");
        }
        JSONObject root = JSON.parseObject(body);
        JSONObject meta = root.getJSONObject("meta");
        if (meta != null) {
            Boolean success = meta.getBoolean("success");
            if (success != null && !success) {
                failBusiness(body, meta.getString("message"));
            }
            Integer code = meta.getInteger("code");
            if (code != null && code != 200) {
                failBusiness(body, "code=" + code + "，" + meta.getString("message"));
            }
        }
        JSONArray data = root.getJSONArray("data");
        return data != null ? data : new JSONArray();
    }

    private void failBusiness(String body, String detail) {
        String msg = StringUtils.defaultString(detail, "");
        log.error("[Wise-HR] 业务失败 detail={}, body={}", msg, body);
        throw new RuntimeException("Wise-HR 业务失败：" + msg + "，response=" + abbreviate(body));
    }

    private static String abbreviate(String text) {
        if (text == null || text.length() <= 2000) {
            return text;
        }
        return text.substring(0, 2000) + "...";
    }

    /** 联调查看交工完整返回；过长时截断并标注总长度 */
    private static final int LOG_RESPONSE_MAX = 65536;

    private static String bodyForLog(String body) {
        if (body == null) {
            return "";
        }
        if (body.length() <= LOG_RESPONSE_MAX) {
            return body;
        }
        return body.substring(0, LOG_RESPONSE_MAX) + "...(truncated,totalBytes=" + body.length() + ")";
    }
}