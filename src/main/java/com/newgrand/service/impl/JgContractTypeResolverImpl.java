package com.newgrand.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.config.SrtCgiProperties;
import com.newgrand.service.JgContractTypeResolver;
import com.newgrand.service.SrtCgiApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JgContractTypeResolverImpl implements JgContractTypeResolver {

    private final SrtCgiApiClient srtCgiApiClient;
    private final SrtCgiProperties srtCgiProperties;

    @Override
    public String resolveGroupCodeByTypeDataCode(String typeDataCode) {
        String code = StringUtils.trimToEmpty(typeDataCode);
        if (StringUtils.isBlank(code)) {
            throw new RuntimeException("无法解析 typeGroupCode：typeDataCode 为空");
        }
        JSONArray groups = fetchContractTypeGroups();
        for (int i = 0; i < groups.size(); i++) {
            JSONObject group = groups.getJSONObject(i);
            if (group == null) {
                continue;
            }
            JSONArray typeList = group.getJSONArray("typeList");
            if (typeList == null || typeList.isEmpty()) {
                continue;
            }
            for (int j = 0; j < typeList.size(); j++) {
                JSONObject type = typeList.getJSONObject(j);
                if (type == null) {
                    continue;
                }
                if (code.equals(StringUtils.trimToEmpty(type.getString("code")))) {
                    String groupCode = StringUtils.trimToEmpty(group.getString("groupCode"));
                    if (StringUtils.isBlank(groupCode)) {
                        throw new RuntimeException("无法解析 typeGroupCode：匹配到 typeDataCode=" + code
                                + " 但同级 groupCode 为空，groupName=" + group.getString("groupName"));
                    }
                    log.info("[交工合同类型1.1] typeDataCode={} 匹配 typeName={}，typeGroupCode={}，groupName={}",
                            code, type.getString("typeName"), groupCode, group.getString("groupName"));
                    return groupCode;
                }
            }
        }
        throw new RuntimeException("无法解析 typeGroupCode：1.1 返回中未找到 typeList.code=" + code);
    }

    private JSONArray fetchContractTypeGroups() {
        String path = srtCgiProperties.getJgContractTypeListPath();
        log.info("[交工合同类型1.1] 开始请求 path={}", path);
        try {
            String raw = srtCgiApiClient.postJson(path, "{}");
            JSONObject root = JSON.parseObject(raw);
            if (!isSuccess(root)) {
                throw new RuntimeException("交工合同类型 1.1 失败：code=" + root.getString("code")
                        + ", msg=" + root.getString("msg"));
            }
            JSONArray data = root.getJSONArray("data");
            if (data == null || data.isEmpty()) {
                throw new RuntimeException("交工合同类型 1.1 返回 data 为空");
            }
            log.info("[交工合同类型1.1] data 分组数={}", data.size());
            return data;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("交工合同类型 1.1 请求异常：" + e.getMessage(), e);
        }
    }

    private static boolean isSuccess(JSONObject root) {
        Integer code = root.getInteger("code");
        if (code == null && root.getString("code") != null) {
            try {
                code = Integer.parseInt(root.getString("code"));
            } catch (NumberFormatException ignored) {
                return false;
            }
        }
        Boolean ok = root.getBoolean("ok");
        return code != null && code == 0 && (ok == null || ok);
    }
}