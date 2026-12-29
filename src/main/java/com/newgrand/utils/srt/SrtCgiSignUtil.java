package com.newgrand.utils.srt;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * 共享服务中心 CGI 签名（与开发者文档 2.1 / 2.2 一致）
 */
public final class SrtCgiSignUtil {

    private SrtCgiSignUtil() {
    }

    /**
     * 获取 accessToken：MD5(MD5(appKey=...&timestamp=...) + "#" + appSecret)
     */
    public static String signForAccessToken(String appKey, String timestamp, String appSecret) {
        String plain = "appKey=" + appKey + "&timestamp=" + timestamp;
        return md5Chain(plain, appSecret);
    }

    /**
     * 刷新 accessToken：MD5(MD5(appKey=...&refreshToken=...&timestamp=...) + "#" + appSecret)
     */
    public static String signForRefreshToken(String appKey, String refreshToken, String timestamp, String appSecret) {
        String plain = "appKey=" + appKey + "&refreshToken=" + refreshToken + "&timestamp=" + timestamp;
        return md5Chain(plain, appSecret);
    }

    private static String md5Chain(String innerPlain, String appSecret) {
        String innerMd5 = DigestUtils.md5Hex(innerPlain);
        return DigestUtils.md5Hex(innerMd5 + "#" + appSecret);
    }
}