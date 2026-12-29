package com.newgrand.controller;
import com.newgrand.utils.i8util.I8RequestNew;
import org.springframework.http.*;
import org.springframework.util.StringUtils;
import org.springframework.core.io.Resource;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResourceAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/image")
public class ImageProxyController {

    private static final Logger log = LoggerFactory.getLogger(ImageProxyController.class);

    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private I8RequestNew i8RequestNew;


    @GetMapping("/proxy")
    public ResponseEntity<Resource> proxyImage(
            @RequestParam("url") String imageUrl) {

        // 2. 基础校验
        if (!StringUtils.hasText(imageUrl)) {
            return ResponseEntity.badRequest().build();
        }

        // 3. URL 白名单校验（可选，防止 SSRF）
        if (!isValidImageUrl(imageUrl)) {
            log.warn("非法图片 URL: {}", imageUrl);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // 4. 重试机制（解决 UnknownHostException 偶发问题）
        int maxRetries = 2;
        long retryDelayMs = 1000;

        for (int i = 0; i <= maxRetries; i++) {
            try {
                HttpHeaders headers = new HttpHeaders();
                String token = getInternalAccessToken();
                if (token != null) {
                    headers.set("Authorization", token);
                }
                headers.set("Accept", "image/*"); // 简化 Accept 头

                // 5. 使用 Resource 作为响应类型
                ResponseEntity<Resource> responseEntity = restTemplate.exchange(
                        imageUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        Resource.class
                );

                if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                    // 6. 直接返回，Spring 会流式传输
                    return ResponseEntity
                            .status(responseEntity.getStatusCode())
                            .headers(responseEntity.getHeaders())
                            .body(responseEntity.getBody());
                } else {
                    // 非 2xx 状态码，记录日志并返回
                    log.warn("图片服务返回非成功状态码: url={}, status={}", imageUrl, responseEntity.getStatusCode());
                    return ResponseEntity.status(HttpStatus.valueOf(responseEntity.getStatusCode().value())).build();
                }

            } catch (ResourceAccessException ex) {
                // 网络异常（如 UnknownHostException、连接超时等）
                if (i == maxRetries) {
                    log.error("代理图片失败（重试{}次）: url={}, error={}", maxRetries, imageUrl, ex.getMessage());
                    return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
                }
                // 等待后重试（指数退避）
                try {
                    TimeUnit.MILLISECONDS.sleep(retryDelayMs * (i + 1));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    log.error("重试过程被中断: {}", imageUrl);
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
            } catch (Exception ex) {
                // 其他未预期异常
                log.error("代理图片发生未预期错误: url={}, error={}", imageUrl, ex.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }

        // 理论上不会到这里
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    // 7. 简单的 URL 校验逻辑
    private boolean isValidImageUrl(String url) {
        // 检查是否是 HTTP/HTTPS
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return false;
        }
        // 可以添加域名白名单
        // if (!url.contains("etonechina.com")) return false;
        return true;
    }

    // 8. 获取内部 Token 的方法（替换成你的实际实现）
    private String getInternalAccessToken() {
        try {
            // 假设有一个静态方法或服务能获取 token
            return i8RequestNew.getToken("0001");
        } catch (Exception e) {
            log.warn("获取Token 失败", e);
            return null;
        }
    }
}