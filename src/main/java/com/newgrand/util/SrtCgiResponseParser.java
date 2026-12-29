package com.newgrand.util;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

/**
 * 共享服务中心 CGI 响应：HTTP 200 且 code=0、ok=true 时，仍可能因 msg/data 表示业务失败。
 */
public final class SrtCgiResponseParser {

    private SrtCgiResponseParser() {
    }

    public static Integer resolveCode(JSONObject root) {
        if (root == null) {
            return null;
        }
        Integer code = root.getInteger("code");
        if (code == null && root.getString("code") != null) {
            try {
                code = Integer.parseInt(root.getString("code").trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return code;
    }

    /** code!=0 或 ok=false */
    public static boolean isEnvelopeFailure(JSONObject root) {
        Integer code = resolveCode(root);
        Boolean ok = root != null ? root.getBoolean("ok") : null;
        return code == null || code != 0 || (ok != null && !ok);
    }

    /**
     * code=0 且 ok 未显式 false 时，根据 msg、data 判断是否仍属业务失败。
     */
    public static boolean isBusinessFailure(JSONObject root) {
        if (root == null) {
            return true;
        }
        String msg = StringUtils.trimToEmpty(root.getString("msg"));
        if (StringUtils.contains(msg, "失败")) {
            return true;
        }
        Object data = root.get("data");
        if (data == null || isEmptyDataObject(data)) {
            return true;
        }
        return false;
    }

    private static boolean isEmptyDataObject(Object data) {
        if (data instanceof JSONObject) {
            return ((JSONObject) data).isEmpty();
        }
        return false;
    }

    public static String message(JSONObject root) {
        return root == null ? "" : StringUtils.trimToEmpty(root.getString("msg"));
    }
}