package com.newgrand.utils.i8util;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.newgrand.domain.model.PostRv;
import com.newgrand.domain.model.RestException;
import com.newgrand.utils.YamlConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 模拟 i8 前端参数，封装并请求推送数据到后端接口
 */
@Slf4j
@Service
public class I8Request {
    //继承InitializingBean ，解决构造函数中使用注入对象报空指针的问题

    static String ngtoken = "";
    //    @Value("${i8.url}")
    private static String i8url = YamlConstants.getPropertiesKey("i8.url");
    //    @Value("${i8.user}")
    private static String i8user = YamlConstants.getPropertiesKey("i8.user");
    //    @Value("${i8.pwd}")
    private static String i8pwd = YamlConstants.getPropertiesKey("i8.pwd");
    //    @Value("${i8.database}")
    private static String i8database = YamlConstants.getPropertiesKey("i8.database");

    //缓冲时间 5小时  //1天
    private final static long EXPIRATIONTIME = 1000 * 60 * 60 * 5;
    public static Map<String, String> keySecretMap = new HashMap();
    public static Map<String, Long> keyTimeMap = new HashMap();

    /*
     * 是否过期
     */
    private static boolean isInvalid(String timeKey) {
        //如果时间key为null或者map里没这个key就查数据库
        if (StringUtils.isEmpty(timeKey) || !keyTimeMap.containsKey(timeKey))
            return false;
        Long expiryTime = keyTimeMap.get(timeKey);
        //如果当前时间大于缓存过期时间就移除map里的数据key
        if (System.currentTimeMillis() > expiryTime.longValue()) {
            keyTimeMap.remove(timeKey);
            return false;
        }
        return true;
    }

    public String PostFormSync(String url, List<NameValuePair> formdata, String ocode) throws Exception {
        //获取token
        String ngToken = keySecretMap.get(ocode);
        //校验时间戳是否超时
        if (StringUtils.isEmpty(ngToken) || !isInvalid(ngToken)) {
            DoLogin(ocode);
            ngToken = keySecretMap.get(ocode);
        }

        if (StringUtils.isEmpty(ngToken)) {
            throw new Exception("获取token失败！");
        }
        PostRv postRv = DoPost(url, formdata, ngToken);
        if (postRv.getSuccess() == false) {//token失效的情况
            DoLogin(ocode);
            ngToken = keySecretMap.get(ocode);
            postRv = DoPost(url, formdata, ngToken);
        }
        return postRv.getResp();
    }

    public PostRv DoPost(String url, List<NameValuePair> formdata, String token) {
        return sendPost(i8url + url, formdata, token);
    }

    private static PostRv sendPost(String postUrl, List<NameValuePair> formdata, String token) {
        PostRv rv = new PostRv();
        rv.setSuccess(true);
        String result = "";
        try {
            /* 1. 获取访问地址URL */
            URL url = new URL(postUrl);

            /* 2. 创建HttpURLConnection对象 */
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            /* 3. 设置请求参数（过期时间，输入、输出流、访问方式），以流的形式进行连接 */

            // 设置请求方式
            connection.setRequestMethod("POST");
            // 设置连接超时时间
            connection.setConnectTimeout(20000);
            // 设置读取超时时间
            connection.setReadTimeout(60000);
            // 设置是否向HttpURLConnection输出
            connection.setDoOutput(true);
            // 设置请求格式
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            // 设置请求Headers(Token)
            connection.setRequestProperty("Authorization", token);
            // 设置是否使用缓存
            connection.setUseCaches(false);
            // 设置此 HttpURLConnection 实例是否应该自动执行 HTTP 重定向
            connection.setInstanceFollowRedirects(true);
            // 添加 HTTP HEAD 中的一些参数。
            // JDK8中，HttpURLConnection默认开启Keep-Alive
            // connection.setRequestProperty("Connection", "Keep-Alive");
            PrintWriter writer = new PrintWriter(connection.getOutputStream());

            /* 4. 处理输入输出 */

            StringBuffer params = new StringBuffer();
            // 表单参数与get形式一样
            for (NameValuePair v : formdata) {
                params.append(v.getName()).append("=").append(URLEncoder.encode(v.getValue(), "utf-8")).append("&");
            }
            writer.write(params.toString());
            writer.flush();

            if (connection != null) {
                InputStream inputStream = null;
                //根据responseCode来获取输入流，此处错误响应码的响应体内容也要获取（看服务端的返回结果形式决定）
                if (HttpURLConnection.HTTP_OK == connection.getResponseCode()) {
                    inputStream = connection.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "utf-8"));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result += line;
                    }
                    /* 5. 断开连接 */
                    connection.disconnect();
                    if (result.contains("错误摘要")) {
                        int begin = result.indexOf("<h3>") + 4;
                        int end = result.indexOf("</h3>");
                        result = result.substring(begin, end).trim();
                        rv.setSuccess(false);
                        rv.setResp(result);
                    }
                } else {
                    inputStream = connection.getErrorStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "utf-8"));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result += line;
                    }
                    /* 5. 断开连接 */
                    connection.disconnect();
                    throw new RuntimeException(result);
                }
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
            rv.setSuccess(false);
            result = e.getMessage();
        } catch (IOException e) {
            e.printStackTrace();
            rv.setSuccess(false);
            result = e.getMessage();
        }
        rv.setResp(result);
        return rv;
    }

    private void DoLogin(String ocode) throws IOException {
        keySecretMap.remove(ocode);
        String surl = i8url + "/api/KernelSession";
        String loginid = i8user;
        List<NameValuePair> params = new ArrayList<>();
        params.add(new BasicNameValuePair("ucode", "NG" + i8database));
        params.add(new BasicNameValuePair("ocode", ocode));
        params.add(new BasicNameValuePair("loginid", loginid));
        DoLogin(surl, ocode, params);
    }

    private static void DoLogin(String url, String ocode, List<NameValuePair> params) throws IOException {
        CloseableHttpResponse response = null;
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        try {
            HttpEntity entity = new UrlEncodedFormEntity(params, "utf-8");
            httpPost.setEntity(entity);
            response = httpClient.execute(httpPost);
            ResponseHandle(response);
            SetHeader(response, ocode);
        } catch (Exception e) {
            log.error("url : " + url + ", msg : " + e.getMessage());
            httpPost.abort();
            //return false;
        } finally {
            httpClient.close();
            response.close();
        }
        //return true;
    }

    private static void SetHeader(CloseableHttpResponse response, String ocode) throws IOException {
        Header[] headers = response.getHeaders("authorization");
        if (headers.length > 0) {
            ngtoken = headers[0].getValue();
            keySecretMap.put(ocode, ngtoken);
            keyTimeMap.put(ngtoken, System.currentTimeMillis() + EXPIRATIONTIME);
        } else {
            // 获取响应体
            HttpEntity httpEntity = response.getEntity();
            if (httpEntity != null) {
                String result = EntityUtils.toString(httpEntity);
                JSONObject res = JSONObject.parseObject(result);
                if (res != null) {
                    ngtoken = res.getString("accesstoken");
                    keySecretMap.put(ocode, ngtoken);
                    keyTimeMap.put(ngtoken, System.currentTimeMillis() + EXPIRATIONTIME);
                }
            }
        }
    }

    private static String ResponseHandle(CloseableHttpResponse response) {
        String result = "";
        // 获取响应体
        HttpEntity httpEntity = null;
        int error = 200;
        try {
            // 获取响应状态
            int statusCode = response.getStatusLine().getStatusCode();
            error = statusCode;
            // 获取响应体
            httpEntity = response.getEntity();
            if (httpEntity != null) {
                result = EntityUtils.toString(httpEntity);
            }
            // 没有正常响应
            if (statusCode < HttpStatus.SC_OK || statusCode >= HttpStatus.SC_MULTIPLE_CHOICES) {
                throw new RuntimeException("statusCode : " + statusCode);
            }
        } catch (RestException | IOException e) {
            result = "i8接口响应：" + error + "，异常原因：" + e.getMessage();
            log.error("HttpClientHelper reponseHandle error", e);
        } finally {
            // 如果httpEntity没有被完全消耗，那么连接无法安全重复使用，将被关闭并丢弃
            try {
                EntityUtils.consume(httpEntity);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return result;
    }
}