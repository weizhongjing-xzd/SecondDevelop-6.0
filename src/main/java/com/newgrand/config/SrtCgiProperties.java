package com.newgrand.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 共享服务中心 CGI 网关配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "srt.cgi")
public class SrtCgiProperties {

    /**
     * 网关根地址，如 http://10.10.10.122/dev-srt-cgi
     */
    private String baseUrl = "";

    private String appKey = "";

    private String appSecret = "";

    private String accessTokenPath = "/api/access/token";

    private String refreshTokenPath = "/api/refresh/token";

    /**
     * accessToken 提前刷新缓冲（秒），默认提前 5 分钟
     */
    private int accessTokenRefreshBufferSeconds = 300;

    /**
     * 1.3 主合同推送（推交工）
     */
    private String mainContractPushJgPath = "/api/cgi/2d2e12123d5f48c4bf89819fd0cc4bcf";

    /**
     * 1.4 主合同推送（推交投），contractId 为 1.3 返回的 jgContractId
     */
    private String mainContractPushJtPath = "/api/cgi/284063ad59ad4fbc8b7de766d154b6c6";

    /**
     * 1.1 获取交工合同类型列表
     */
    private String jgContractTypeListPath = "/api/cgi/8008169dcb304b22b87d74f86cc34413";

    /**
     * 1.6 变更合同推送（推交工）
     */
    private String changeContractPushJgPath = "/api/cgi/eb653b5bcd1e47d68ab7ebad1be587c7";

    /**
     * 1.7 变更合同推送（推交投），contractId 为 1.6 返回的 jgContractId
     */
    private String changeContractPushJtPath = "/api/cgi/8eb1a84d9d644c7584ea1f19ae055b91";
}