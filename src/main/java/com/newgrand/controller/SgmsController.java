package com.newgrand.controller;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.I8ResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.Charset;

/**
 * @Author: zhanglixin
 * @Data: 2024/1/24 14:05
 * @Description: TODO
 *               这个接口sgms:url: <a href="http://xzgl.zhinengjianshe.com"></a> 前面加上http://,返回数据可以接收到，但是数据显示未登录
 */
@Slf4j
@Api(tags = "飞博接口")
@RestController
@RequestMapping("/Sgms")
public class SgmsController {

    @Value("${sgms.url}")
    private String sgmsUrl;

    @Value("${sgms.appid}")
    private String sgmsAppid;

    @Value("${sgms.appSecret}")
    private String sgmsAppSecret;

    @ApiOperation(value = "查询接口", notes = "查询接口", produces = "application/json")
    @RequestMapping(value = "/query", method = RequestMethod.GET)
    I8ReturnModel query(String cellphone) {
        try
        {
            if(StringUtils.isEmpty(cellphone)){
                return I8ResultUtil.error("未获取到相关用户信息");
            }
            //获取飞博token
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String tokenRtn = HttpHelper.Get(sgmsUrl+"/sgms/api/open/accessToken/get?appId="+sgmsAppid+"&appSecret="+sgmsAppSecret,headers);
            JSONObject tokenJO = JSONObject.parseObject(tokenRtn);
            if(tokenJO.getBooleanValue("success")){
                JSONObject dataJO = tokenJO.getJSONObject("data");
                String accessToken = dataJO.getString("accessToken");

                //查询消息
                JSONObject root_push = new JSONObject();
                root_push.put("cellphone",cellphone);
                StringEntity entity = new StringEntity(root_push.toJSONString(), Charset.forName("UTF-8"));
                entity.setContentType("application/json");
                Header[] headers2 = new Header[]{new BasicHeader("Content-Type","application/json"),
                        new BasicHeader("Authorization",accessToken)
                };
//                Header[] headers2 = new Header[]{
//                        new BasicHeader("Content-Type","application/json"),
//                        new BasicHeader("openToken",accessToken)
//                };
                String msgRtn = HttpHelper.Post(sgmsUrl+"/sgms/openApi/message/queryMessage",entity,headers2);
//                String msgRtn = HttpHelper.Post(sgmsUrl+"/sgms/api/message/queryMessage",entity,headers2);
                JSONObject msgJO = JSONObject.parseObject(msgRtn);
                if(msgJO.getBooleanValue("success")){
                    JSONArray rowsJA = msgJO.getJSONArray("rows");
                    int count = rowsJA.size();
                    if(count==0){
                        return I8ResultUtil.success("未查询到消息列表");
                    }else{
                        JSONArray list = new JSONArray();
                        for(int i=0;i<count;i++){
                            JSONObject row = rowsJA.getJSONObject(i);
                            JSONObject item = new JSONObject();
                            item.put("title",row.getString("title"));
                            item.put("createdTime",row.getString("createdTime"));
                            item.put("url",sgmsUrl+"/sgms/phoneOrgCodeLogin?cellphone="+cellphone+"&redirectUrl="+ URLEncoder.encode(row.getString("url"),"UTF-8"));
                            list.add(item);
                        }
                        return I8ResultUtil.success("查询成功",list);
                    }
                }else{
                    return I8ResultUtil.error(msgJO.getString("message"));
                }

            }else{
                return I8ResultUtil.error(tokenJO.getString("message"));
            }

        }catch (Exception ex){
            return I8ResultUtil.error("接口出现异常:"+ex.getMessage());
        }
    }
}
