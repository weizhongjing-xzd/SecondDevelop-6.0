package com.newgrand.utils.i8util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * @Author: zhanglixin
 * @Data: 2023/7/6 17:57
 * @Description: TODO
 */
@Service
public class EASTokenHelper {

    @Value("${eas.url}")
    private String easUrl;

    @Value("${eas.dcName}")
    private String easDcName;

    @Value("${eas.appid}")
    private String easAppid;

    @Value("${eas.username}")
    private String easUsername;

    @Value("${eas.password}")
    private String easPassword;

    public String GetToken() throws IOException {
        String token = "";
        // 获取响应体
        HttpEntity httpEntity = null;
        String tokenUrl = easUrl + "/easportal/openapi/login?authPattern=BaseDB&dcName="+easDcName+"&isEncodePwd=0&language=l2&password="+easPassword+"&user="+easUsername+"&appid="+easAppid;//
        CloseableHttpResponse response = null;
        String result = "";
        HttpGet httpGet = new HttpGet(tokenUrl);
        try {
            CloseableHttpClient httpClient = HttpClients.createDefault();
            response = httpClient.execute(httpGet);
            // 获取响应状态
            int statusCode = response.getStatusLine().getStatusCode();
            // 获取响应体
            httpEntity = response.getEntity();
            if (httpEntity != null) {
                result = EntityUtils.toString(httpEntity);
                JSONObject tokenJO = JSON.parseObject(result);
                if (tokenJO != null && tokenJO.getString("errCode").equals("0")) {
                    String tokenData = tokenJO.getString("data");
                    JSONObject tokenJOData = JSON.parseObject(tokenData);
                    token = tokenJOData.getString("token");
                }
            }
            // 没有正常响应
            if (statusCode < HttpStatus.SC_OK || statusCode >= HttpStatus.SC_MULTIPLE_CHOICES) {
                throw new RuntimeException("statusCode : " + statusCode);
            }

        } catch (Exception e) {
            httpGet.abort();
            result = e.getMessage();
            return "";
        } finally {
            // 如果httpEntity没有被完全消耗，那么连接无法安全重复使用，将被关闭并丢弃
            try {
                EntityUtils.consume(httpEntity);
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (response != null) {
                response.close();
            }
        }
        return token;
    }
}
