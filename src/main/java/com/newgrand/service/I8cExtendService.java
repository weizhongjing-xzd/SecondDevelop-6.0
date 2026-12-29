package com.newgrand.service;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class I8cExtendService {


    @Value("${i8.url}")
    private String url;

    /**
     * I8登录
     * @return
     */
    public String[] i8Login(String url) {
        String sUrl = url + "/api/KernelSessionNew?ucode=0001&loginid=sys&ocode=A00";
        String result = HttpRequest
                .get(sUrl)
                .timeout(20000)
                .execute()
                .body();
        JSONObject object = JSONObject.parseObject(result);
        Long userId = object.getLong("userid");
        Long hrId = object.getLong("hrid");
        Long orgId = object.getLong("orgid");
        String accessToken = object.getString("accesstoken");
        String[] strArr = new String[] {accessToken, String.valueOf(userId)};
        return strArr;
    }

    public JSONObject extendFun(String extendFunName, String encodeParams) {
        String[] i8Info = i8Login(url);
        Map<String, String> headersMap = new HashMap<>(1);
        headersMap.put("Authorization", i8Info[0]);
        Map<String, Object> formMap = new HashMap<>(5);
        formMap.put("encodeParams", encodeParams);
        String query = "?funcName=" + extendFunName +"&_dc="+ System.currentTimeMillis();
        String sUrl = url + "/Addin/ExtendFunc/Action" + query;
        String result = HttpRequest
                .post(sUrl)
                .headerMap(headersMap, false)
                .form(formMap)
                .timeout(20000)
                .execute()
                .body();

        return JSONObject.parseObject(result);
    }
}
