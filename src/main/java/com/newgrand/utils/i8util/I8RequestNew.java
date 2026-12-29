package com.newgrand.utils.i8util;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.newgrand.domain.model.I8ReturnModelNew;
import com.newgrand.utils.JSONValid;
import com.newgrand.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import com.github.benmanes.caffeine.cache.Cache;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.NameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;

/**
 * 模拟 i8 前端参数，封装并请求推送数据到后端接口
 */
@Slf4j
@Service
public class I8RequestNew {
    //继承InitializingBean ，解决构造函数中使用注入对象报空指针的问题

    @Value("${i8.ip}")
    private String i8url;
    @Value("${i8.user}")
    private String i8user;
    @Value("${i8.pwd}")
    private String i8pwd;
    @Value("${i8.database}")
    private String i8database;
    @Value("${i8.ocode}")
    private String i8ocode;


    @Autowired
    Cache<String, String> accessToken;

    /*
     *  校验 token 时间戳是否超时
     */
//    private static boolean isInvalid(String timeKey) {
//        //如果时间key为null或者map里没这个key就查数据库
//        if (StringUtils.isEmpty(timeKey) || !keyTimeMap.containsKey(timeKey))
//            return false;
//        Long expiryTime = keyTimeMap.get(timeKey);
//        //如果当前时间大于缓存过期时间就移除map里的数据key
//        if (System.currentTimeMillis() > expiryTime) {
//            keyTimeMap.remove(timeKey);
//            return false;
//        }
//        return true;
//    }

    /**
     * form表单提交
     *
     * @param funcUrl
     * @param formdata
     * @return
     */
    public I8ReturnModelNew<String> PostFormSync(String funcUrl, List<NameValuePair> formdata) {
        return PostFormSyncByOcode(funcUrl, formdata, i8ocode);
    }

    /**
     * 根据操作员同步（获取）数据
     *
     * @param funcUrl
     * @param formdata
     * @param userNo
     * @return
     */
    public I8ReturnModelNew<String> PostFormByUser(String funcUrl, List<NameValuePair> formdata, String userNo) {
        //获取token
        String ngToken = getTokenByUser(userNo);
        I8ReturnModelNew<String> I8ReturnModelNew = sendPostStr(i8url + funcUrl, formdata, ngToken);
        if (!I8ReturnModelNew.getIsOk()) {
            ngToken = getTokenByUser(userNo);
            I8ReturnModelNew = sendPostStr(i8url + funcUrl, formdata, ngToken);
        }
        if (I8ReturnModelNew.getIsOk()) {
            return I8ReturnModelNew.getI8Return(I8ReturnModelNew.getData());
        }
        return I8ReturnModelNew;
    }

    /**
     * 根据组织编码同步（获取）数据
     *
     * @param funcUrl
     * @param formdata
     * @param ocode
     * @return
     */
    public I8ReturnModelNew<String> PostFormSyncByOcode(String funcUrl, List<NameValuePair> formdata, String ocode) {
        if (StringUtils.isEmpty(ocode)) {
            ocode = i8ocode;
        }
        //获取token
        String ngToken = getTokenByOcode(ocode);
        I8ReturnModelNew<String> I8ReturnModelNew = sendPostStr(i8url + funcUrl, formdata, ngToken);
        if (!I8ReturnModelNew.getIsOk()) {
            ngToken = getTokenByOcode(ocode);
            I8ReturnModelNew = sendPostStr(i8url + funcUrl, formdata, ngToken);
        }
        if (I8ReturnModelNew.getIsOk()) {
            return /*I8ReturnModelNew.getI8Return(I8ReturnModelNew.getData().toString())*/I8ReturnModelNew;
        }
        return I8ReturnModelNew;
    }

    /**
     * POST
     *
     * @param postUrl
     * @param formdata
     * @param token
     * @return
     */
    private static I8ReturnModelNew<String> sendPostStr(String postUrl, List<NameValuePair> formdata, String token) {
        return sendFormPost(postUrl, formdata, token);
    }

    /**
     * POST
     *
     * @param postUrl
     * @param formdata
     * @param token
     * @return
     */
    private static I8ReturnModelNew<String> sendFormPost(String postUrl, List<NameValuePair> formdata, String token) {
        StringBuilder result = new StringBuilder();
        HttpURLConnection connection = null;
        try {
//            信任所有SSL证书
           /* HttpsURLConnection.setDefaultHostnameVerifier(new I8Request().new NullHostNameVerifier());
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());*/

            /* 1. 获取访问地址URL */
            URL url = new URL(postUrl);

            /* 2. 创建HttpURLConnection对象 */
            connection = (HttpURLConnection) url.openConnection();

            /* 3. 设置请求参数（过期时间，输入、输出流、访问方式），以流的形式进行连接 */
            // 设置请求方式
            connection.setRequestMethod("POST");
            // 设置连接超时时间
            connection.setConnectTimeout(20000);
            // 设置读取超时时间
            connection.setReadTimeout(60000);
            // 设置是否向HttpURLConnection输出
            connection.setDoOutput(true);
            // 设置是否使用缓存
            connection.setUseCaches(false);
            // 设置此 HttpURLConnection 实例是否应该自动执行 HTTP 重定向
            connection.setInstanceFollowRedirects(true);
            // 添加 HTTP HEAD 中的一些参数。
            // 设置请求格式
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            // JDK8中，HttpURLConnection默认开启Keep-Alive
            connection.setRequestProperty("Connection", "Keep-Alive");
            // 设置请求Headers(Token)
            if (!StringUtils.isEmpty(token)) {
                connection.setRequestProperty("Authorization", token);
            }

            /* 4. 处理输入输出 */
            StringBuilder params = new StringBuilder();
            // 表单参数与get形式一样
            for (NameValuePair v : formdata) {
                params.append(v.getName()).append("=").append(URLEncoder.encode(v.getValue(), "utf-8")).append("&");
            }
            PrintWriter writer = new PrintWriter(connection.getOutputStream());
            writer.write(params.toString());
            writer.flush();
            writer.close();

            InputStream inputStream = connection.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }


            //特殊处理一下供应商、客户引用的时候，系统的返回
            if (url.toString().contains("/DMC/Enterprise/CustomFile/SaveCustomFileByImportEnt") || url.toString().contains("/DMC/Enterprise/SupplyFile/SaveSupplyFileByImportEnt")) {
                return I8ReturnModelNew.success("请求成功", result.toString());
            }
            //特殊处理一下自定义表单的save返回
            if (url.toString().contains("/sup/customServer/save")) {
                return I8ReturnModelNew.handleCustomResponse(result.toString());
            }
            if (JSON.parseObject(result.toString()).containsKey("Code") && JSON.parseObject(result.toString()).get("Success").equals(true)) {
                return I8ReturnModelNew.success("请求成功", result.toString());
            }
            //根据responseCode来获取输入流，此处错误响应码的响应体内容也要获取（看服务端的返回结果形式决定）
//            if (HttpURLConnection.HTTP_OK == connection.getResponseCode()) {
            if (JSON.parseObject(result.toString()).get("Data") != null && !JSON.parseObject(result.toString()).get("Status").equals("error")) {
                return I8ReturnModelNew.returnData(result.toString());
            }
            if (JSON.parseObject(result.toString()).get("Status") != null && JSON.parseObject(result.toString()).get("Status").equals("error")) {
                return I8ReturnModelNew.error(JSON.parseObject(result.toString()).getString("Msg"));
            }
            return I8ReturnModelNew.success("请求成功", result.toString());
//            }
//            return I8ReturnModelNew.error(String.valueOf(connection.getResponseCode()), result.toString());
        } catch (Exception ex) {
            log.error(postUrl + "，请求异常：" + ex.getMessage());
            return I8ReturnModelNew.error("请求异常：" + ex.getMessage());
        } finally {
            /* 5. 断开连接 */
            assert connection != null;
            connection.disconnect();
        }
    }


    /**
     * POST
     *
     * @param postUrl
     * @param body
     * @param token
     * @return
     */
    private static I8ReturnModelNew<String> sendPost(String postUrl, String body, String token) {
        StringBuilder result = new StringBuilder();
        HttpURLConnection connection = null;
        try {
//            信任所有SSL证书
//            HttpsURLConnection.setDefaultHostnameVerifier(new I8Request().new NullHostNameVerifier());
//            SSLContext sc = SSLContext.getInstance("TLS");
//            sc.init(null, trustAllCerts, new SecureRandom());
//            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

            /* 1. 获取访问地址URL */
            URL url = new URL(postUrl);

            /* 2. 创建HttpURLConnection对象 */
            connection = (HttpURLConnection) url.openConnection();

            /* 3. 设置请求参数（过期时间，输入、输出流、访问方式），以流的形式进行连接 */
            // 设置请求方式
            connection.setRequestMethod("POST");
            // 设置连接超时时间
            connection.setConnectTimeout(20000);
            // 设置读取超时时间
            connection.setReadTimeout(60000);
            // 设置是否向HttpURLConnection输出
            connection.setDoOutput(true);
            // 设置是否使用缓存
            connection.setUseCaches(false);
            // 设置此 HttpURLConnection 实例是否应该自动执行 HTTP 重定向
            connection.setInstanceFollowRedirects(true);
            // 添加 HTTP HEAD 中的一些参数。
            // 设置请求格式
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            // JDK8中，HttpURLConnection默认开启Keep-Alive
            connection.setRequestProperty("Connection", "Keep-Alive");
            // 设置请求Headers(Token)
            if (!StringUtils.isEmpty(token)) {
                connection.setRequestProperty("Authorization", token);
            }

            /* 4. 处理输入输出 */
            DataOutputStream out = new DataOutputStream(connection.getOutputStream());
            out.write(body.getBytes(StandardCharsets.UTF_8));
            out.flush();
            out.close();

            InputStream inputStream = connection.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
            //根据responseCode来获取输入流，此处错误响应码的响应体内容也要获取（看服务端的返回结果形式决定）
//            if (HttpURLConnection.HTTP_OK == connection.getResponseCode()) {
            return I8ReturnModelNew.success("请求成功", result.toString());
//            }
//            return I8ReturnModelNew.error(String.valueOf(connection.getResponseCode()), result.toString());
        } catch (Exception ex) {
            log.info(postUrl + "，请求异常：" + ex.getMessage());
            return I8ReturnModelNew.error("请求异常：" + ex.getMessage());
        } finally {
            /* 5. 断开连接 */
            assert connection != null;
            connection.disconnect();
        }
    }

    /**
     * GET
     *
     * @param postUrl
     * @param formdata
     * @param token
     * @return
     */
    private static I8ReturnModelNew<String> sendGet(String postUrl, List<NameValuePair> formdata, String token) {
        StringBuilder result = new StringBuilder();
        HttpURLConnection connection = null;
        try {
//            信任所有SSL证书
//            HttpsURLConnection.setDefaultHostnameVerifier(new I8Request().new NullHostNameVerifier());
//            SSLContext sc = SSLContext.getInstance("TLS");
//            sc.init(null, trustAllCerts, new SecureRandom());
//            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

            /* 1. 获取访问地址URL */
            URL url = new URL(postUrl);

            /* 2. 创建HttpURLConnection对象 */
            connection = (HttpURLConnection) url.openConnection();

            /* 3. 设置请求参数（过期时间，输入、输出流、访问方式），以流的形式进行连接 */
            // 设置请求方式
            connection.setRequestMethod("GET");
            // 设置连接超时时间
            connection.setConnectTimeout(20000);
            // 设置读取超时时间
            connection.setReadTimeout(30000);
            // 设置是否向HttpURLConnection输出
            connection.setDoOutput(true);
            // 设置是否使用缓存
            connection.setUseCaches(true);
            // 设置此 HttpURLConnection 实例是否应该自动执行 HTTP 重定向
            connection.setInstanceFollowRedirects(true);
            // 添加 HTTP HEAD 中的一些参数。
            // JDK8中，HttpURLConnection默认开启Keep-Alive
            connection.setRequestProperty("Connection", "Keep-Alive");
            // 设置请求Headers(Token)
            if (!StringUtils.isEmpty(token)) {
                connection.setRequestProperty("Authorization", token);
            }
            InputStream inputStream = connection.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

        } catch (Exception ex) {
            log.error(postUrl + "，请求异常：" + ex.getMessage());
            return I8ReturnModelNew.error("请求异常：" + ex.getMessage());
        } finally {
            /* 5. 断开连接 */
            assert connection != null;
            connection.disconnect();
        }
        return I8ReturnModelNew.success("请求成功", result.toString());
    }

    public  String getToken(String ocode){
        String ngToken = getToken(ocode,"sys");
        return ngToken;
    }

    private String getTokenByOcode(String ocode) {
        String ngToken = accessToken.asMap().get(ocode);
        if (StringUtils.isEmpty(ngToken)) {
            ngToken = getToken(ocode, i8user);
            accessToken.put(ocode, ngToken);
        }
        return ngToken;
    }

    private String getTokenAndCache(String ocode) {
        String ngToken = getToken(ocode, i8user);
        accessToken.put(ocode, ngToken);
        return ngToken;
    }

    private String getTokenByUser(String userNo) {
        String ngToken = accessToken.asMap().get(userNo);
        if (StringUtils.isEmpty(ngToken)) {
            ngToken = getToken(i8ocode, userNo);
            accessToken.put(userNo, ngToken);
        }
        return ngToken;
    }

    private String getToken(String ocode, String userNo) {
        return getToken(i8url + "/api/KernelSessionNew", ocode, userNo, i8database, i8pwd);
    }

    /**
     * 获取产品 Token
     *
     * @param i8url
     * @param ocode
     * @param userNo
     * @param i8database
     * @return
     */
    private static String getToken(String i8url, String ocode, String userNo, String i8database, String i8pwd) {
        List<NameValuePair> params = new ArrayList<>();
        i8url += "?ucode=" + i8database + "&ocode=" + ocode + "&loginid=" + userNo + "&pwd=" + Base64.getEncoder().encodeToString(i8pwd.getBytes());
        I8ReturnModelNew<String> returnModel = sendFormPost(i8url, params, "");
        if (ObjectUtils.isNull(returnModel) || !returnModel.getIsOk()) {
            log.error("获取token失败！" + returnModel.getMessage());
            throw new RuntimeException("获取token失败！" + returnModel.getMessage());
        }
        JsonNode data = JacksonUtil.toJsonNode(returnModel.getData());
        assert data != null : "获取Token失败！";
        if ("Success".equalsIgnoreCase(data.get("status").asText()) && "ApporgNotExist".equalsIgnoreCase(data.get("errmsg").asText())) {
            throw new RuntimeException("获取token失败：无对应权限");
        }
        if ("UnSuccess".equalsIgnoreCase(data.get("status").asText())) {
            throw new RuntimeException("获取token失败：" + data.get("errmsg"));
        }
        return data.get("accesstoken").asText();
    }

    /**
     * 根据表名获取主键（产品提供）
     */
    public List<String> getPhIdList(String tableName, Integer needCount) {
        if (StringUtils.isEmpty(tableName)) {
            throw new RuntimeException("生成主键失败-TableName不能为空或者null");
        }
        HashMap<String, Object> map = new HashMap<>();
        map.put("NeedCount", needCount);
        map.put("PrimaryName", "phid");
        map.put("Step", "1");
        map.put("TableName", tableName);
        map.put("CuOrOrgId", "0");

        I8ReturnModelNew<String> returnModel = sendPost(i8url + "/api/common/billno/GetBillIdIncrease", JacksonUtil.obj2String(map), getTokenByOcode(i8ocode));
        if (!returnModel.getIsOk()) {
            returnModel = sendPost(i8url + "/api/common/billno/GetBillIdIncrease", JacksonUtil.obj2String(map), getTokenByOcode(i8ocode));
        }
        if (returnModel.getIsOk()) {
            if (JSONValid.isJsonStrByGson(returnModel.getData())) {
                throw new RuntimeException("生成主键失败-" + returnModel.getData());
            }
            JsonNode backData = JacksonUtil.toJsonNode(returnModel.getData());
            assert backData != null : "获取接口返回结果失败！";
            return backData.findValuesAsText("BillIdList");
        }
        throw new RuntimeException("生成主键失败-" + returnModel.getMessage());
    }
}