package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.Fg3EnterpriseMapper;
import com.newgrand.mapper.FgOrglistMapper;
import com.newgrand.mapper.Pcm3CntProjbalMapper;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.Pcm3CntProjbal;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.i8util.*;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/9 17:19
 * @Description: TODO
 */
@Service
public class PaybillService {
    @Autowired
    private I8Request i8Request;

    @Autowired
    private EntityConverter entityConverter;
    @Autowired
    private EASTokenHelper easTokenHelper;

    @Autowired
    private Pcm3CntProjbalMapper pcm3CntProjbalMapper;

    @Value("${eas.url}")
    private String easUrl;

    @Autowired
    private UipLog uipLog;

    @Autowired
    private FgOrglistMapper fgOrglistMapper;


    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    public I8ReturnModel save(String data) {
        try {
            uipLog.info("paybill", "接收到的数据", data);

        }catch (Exception ex){

        }
        return I8ResultUtil.success();
    }

    public I8ReturnModel check(String phid) {
        try {
            uipLog.info("paybillcheck", "接收到的数据", phid);
            JSONObject pushJO = new JSONObject();
            pushJO.put("api","PayRequestFacade-audit");
            Pcm3CntProjbal pcm3CntProjbal = pcm3CntProjbalMapper.selectById(phid);
            String easid = pcm3CntProjbal.getUserEasId();
            if(StringUtils.isEmpty(easid)){
                return I8ResultUtil.success("该单据未推送金蝶无需调用接口.");
            }
            pushJO.put("data","[\""+easid+"\"]");
            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("paybillcheck", "同步金蝶","phid:" + phid+",推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("paybillcheck", "同步金蝶","phid:" + phid+",返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){
                JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                JSONObject resultJO = rtndataJO.getJSONObject("result");
                if("0".equals(resultJO.getString("code"))){
                    //金蝶id  金蝶编码
                    String data = resultJO.getString("data");
                    //更新同步标志
                    new Thread(() -> {
                        try {
                            Thread.sleep(5000);
                            Date nowTime = new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String pushTime = sdf.format(nowTime);

                            //更新同步标志
                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("phid", phid);
                            updateWrapper.set("user_push_eas_flag","1");
                            updateWrapper.set("user_push_eas_time",pushTime);
                            updateWrapper.set("user_eas_id",data);
                            //pcm3CntProjbalMapper.update(null,updateWrapper);

                        } catch (Exception e) {
                            uipLog.info("paybillcheck","更新同步标记异常:",e.getMessage());
                        }
                    }).start();
                    return I8ResultUtil.success("推送成功.");
                }else{
                    return I8ResultUtil.error("推送返回失败:"+resultJO.getString("msg"));
                }
            }else{
                return I8ResultUtil.error("推送失败:"+rtnJO.getString("errMsg"));
            }
        }catch (Exception ex){
            return I8ResultUtil.error("推送异常:"+ex.getMessage());
        }
    }

    public I8ReturnModel uncheck(String phid) {
        try {
            uipLog.info("paybilluncheck", "接收到的数据", phid);
            JSONObject pushJO = new JSONObject();
            pushJO.put("api","PayRequestFacade-unAudit");
            Pcm3CntProjbal pcm3CntProjbal = pcm3CntProjbalMapper.selectById(phid);
            String easid = pcm3CntProjbal.getUserEasId();
            if(StringUtils.isEmpty(easid)){
                return I8ResultUtil.success("该单据未推送金蝶无需调用接口.");
            }
            pushJO.put("data","[\""+easid+"\"]");
            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("paybilluncheck", "同步金蝶","phid:" + phid+",推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("paybilluncheck", "同步金蝶","phid:" + phid+",返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){
                JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                JSONObject resultJO = rtndataJO.getJSONObject("result");
                if("0".equals(resultJO.getString("code"))){
                    //金蝶id  金蝶编码
                    String data = resultJO.getString("data");
                    //更新同步标志
                    new Thread(() -> {
                        try {
                            Thread.sleep(5000);
                            Date nowTime = new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String pushTime = sdf.format(nowTime);

                            //更新同步标志
                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("phid", phid);
                            updateWrapper.set("user_push_eas_flag","1");
                            updateWrapper.set("user_push_eas_time",pushTime);
                            updateWrapper.set("user_eas_id","");
                            pcm3CntProjbalMapper.update(null,updateWrapper);

                        } catch (Exception e) {
                            uipLog.info("paybilluncheck","更新同步标记异常:",e.getMessage());
                        }
                    }).start();
                    return I8ResultUtil.success("推送成功.");
                }else{
                    return I8ResultUtil.error("推送返回失败:"+resultJO.getString("msg"));
                }
            }else{
                return I8ResultUtil.error("推送失败:"+rtnJO.getString("errMsg"));
            }
        }catch (Exception ex){
            return I8ResultUtil.error("推送异常:"+ex.getMessage());
        }
    }
}
