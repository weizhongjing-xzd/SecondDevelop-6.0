package com.newgrand.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newgrand.domain.model.ESBVoucherReturnModel;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.model.KingDeeVoucher;
import com.newgrand.mapper.Gl3VoucherMapper;
import com.newgrand.service.AsyncService;
import com.newgrand.utils.i8util.I8ResultUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EtonUtil {

    private final AsyncService asyncService;
    private final ObjectMapper objectMapper;

    @Value("${esb.url}")
    private String esbUrl;
    @Value("${esb.appTokenUrl}")
    private String appTokenUrl;
    @Value("${esb.appId}")
    private String appId;
    @Value("${esb.appSecret}")
    private String appSecret;
    @Value("${esb.accessTokenUrl}")
    private String accessTokenUrl;
    @Value("${esb.tenantid}")
    private String tenantid;
    @Value("${esb.accountId}")
    private String accountId;
    @Value("${esb.user}")
    private String user;

    public String getAppToken(){
        log.info("当前调用接口地址：{}",esbUrl);
        JSONObject data = new JSONObject();
        data.put("appSecret",appSecret);
        data.put("appId",appId);
        data.put("tenantid",tenantid);
        data.put("accountId",accountId);
        data.put("language","zh_CN");
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, JSONObject.toJSONString(data));
        Request request = new Request.Builder()
                .url(esbUrl+appTokenUrl)
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .build();
        try {
            Response response = client.newCall(request).execute();
            String rawResponse = response.body().string();
            System.out.println(rawResponse);
            JSONObject ret = JSON.parseObject(rawResponse);
            if(!ret.get("state").equals("success")){
                throw new RuntimeException("获取app_token失败："+rawResponse);
            }
            Object tokenObj = ret.get("data");
            JSONObject retData = JSONObject.parseObject(tokenObj.toString());
            if(retData.getBooleanValue("success")){
                String appToken = retData.getString("app_token");
                return getAccessToken(appToken);
            }
            throw new RuntimeException(retData.getString("error_desc"));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getAccessToken(String appToken){
        JSONObject data = new JSONObject();
        data.put("user",user);
        data.put("usertype","Mobile");
        data.put("apptoken",appToken);
        data.put("tenantid",tenantid);
        data.put("accountId",accountId);
        data.put("language","zh_CN");
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/json");

        RequestBody body = RequestBody.create(mediaType, JSONObject.toJSONString(data));
        Request request = new Request.Builder()
                .url(esbUrl+accessTokenUrl)
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .build();
        try {
            Response response = client.newCall(request).execute();
            String rawResponse = response.body().string();
            System.out.println(rawResponse);
            JSONObject ret = JSON.parseObject(rawResponse);
            if(!ret.get("state").equals("success")){
                throw new RuntimeException("获取access_token失败："+rawResponse);
            }
            Object tokenObj = ret.get("data");
            JSONObject retData = JSONObject.parseObject(tokenObj.toString());
            if(retData.getBooleanValue("success")){
                return retData.getString("access_token");
            }
            throw new RuntimeException(retData.getString("error_desc"));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public I8ReturnModel postVoucherToESB(List<KingDeeVoucher> vouchers){

        String url = esbUrl+"/kapi/v2/cico/gl/gl_voucher/general_voucher_add";
        String accessToken = getAppToken();
        String phid = vouchers.get(0).getId();
        vouchers.get(0).setId(null); // 传递id值，未知是否影响推送这里置空
        String status = "推送失败";
        String message = null;
        String retId = null;
        String retCode = null;
        JSONObject data = new JSONObject();
        data.put("data",vouchers);
        data.put("forcedsubmit","submit");
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/json");
        log.info("请求推送凭证地址：{}",url);
        log.info("请求推送凭证json：{}",JSONObject.toJSONString(data));
        RequestBody body = RequestBody.create(mediaType, JSONObject.toJSONString(data));
        Request request = new Request.Builder()
                .url(url)
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .addHeader("accessToken", accessToken)
                .build();
        try {
            Response response = client.newCall(request).execute();
            String rawResponse = response.body().string();
            log.info("请求推送凭证返回：{}",rawResponse);
            ObjectMapper mapper = new ObjectMapper();
            ESBVoucherReturnModel ret = mapper.readValue(rawResponse, ESBVoucherReturnModel.class);
            if(!ret.isStatus()){
                if(null != ret.getData()){
                    List<String> messages = ret.getData().getResult().get(0).getErrors().get(0).getRowMsg();
                    for(String msg : messages){
                        message += msg;
                    }
                }else{
                    message = ret.getMessage();
                }
                return I8ResultUtil.error("凭证id"+phid+"推送失败:"+message);
            }
            retId = ret.getData().getResult().get(0).getId();
            retCode = ret.getData().getResult().get(0).getNumber();
            status = "推送成功";
            return I8ResultUtil.success(ret.getData().getResult().get(0).getId());
        } catch (IOException e) {
            message = e.getMessage();
            throw new RuntimeException(e);
        }finally {
            asyncService.updateVoucherPushStatus(phid,status,retId,retCode,message);
        }

    }


}
