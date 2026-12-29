package com.newgrand.utils;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SoapClientUtil {

    /**
     * 发送 SOAP 请求
     * @param endpointUrl SOAP 服务地址
     * @param soapAction  SOAPAction 头（可为空）
     * @param soapXml     完整的 SOAP 请求 XML
     * @return 响应内容（字符串）
     */
    public static String sendSoapRequest(String endpointUrl, String soapAction, String soapXml) throws Exception {
        // 1. 创建连接
        URL url = new URL(endpointUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();

        // 2. 设置请求方法、头信息和超时
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "text/xml; charset=GB2312");
        if (soapAction != null && !soapAction.isEmpty()) {
            connection.setRequestProperty("SOAPAction", soapAction);
        }
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setDoOutput(true);

        // 3. 发送请求（处理GB2312编码）
        try (DataOutputStream wr = new DataOutputStream(connection.getOutputStream())) {
            byte[] xmlBytes = soapXml.getBytes("GB2312");
            wr.write(xmlBytes);
            wr.flush();
        }

        // 4. 获取响应
        int responseCode = connection.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new RuntimeException("HTTP请求失败，状态码: " + responseCode);
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
        }

        return response.toString();
    }
}