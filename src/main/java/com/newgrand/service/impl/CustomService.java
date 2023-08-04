package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.Fg3CustomfileMapper;
import com.newgrand.mapper.Fg3EnterpriseMapper;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.i8util.EASTokenHelper;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.I8ResultUtil;
import com.newgrand.utils.i8util.StringHelper;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/2 11:05
 * @Description: TODO
 */
@Service
public class CustomService {

    @Autowired
    private UipLog uipLog;

    @Autowired
    private UIPCommonMapper uipCommonMapper;

    @Autowired
    private EASTokenHelper easTokenHelper;

    @Value("${eas.url}")
    private String easUrl;

    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    @Autowired
    private Fg3CustomfileMapper fg3CustomfileMapper;


    public I8ReturnModel syncEas(String phid) {
        try{
            uipLog.info("custom", "同步金蝶客户","phid:"+phid);
            List<Map<String,Object>> dataMap = uipCommonMapper.dynamicSql("select * from sec_dev_eas_customer where phid="+phid);
            if(dataMap==null||dataMap.size()==0){
                return I8ResultUtil.error("phid:"+phid+";未查询到满足条件的数据.");
            }
            Map<String,Object> data = dataMap.get(0);
            JSONObject pushJO = new JSONObject();
            pushJO.put("api","BasedataFacade-importCustomer");
            String ent_id = StringHelper.nullToEmpty(data.get("ent_id"));
            JSONObject dataJO = new JSONObject();
            dataJO.put("bostype", StringHelper.nullToEmpty(data.get("bostype")));
            dataJO.put("op", StringHelper.nullToEmpty(data.get("op")));

            JSONObject DataHeadJO = new JSONObject();
            DataHeadJO.put("creator", StringHelper.nullToEmpty(data.get("creator")));
            DataHeadJO.put("createTime", StringHelper.nullToEmpty(data.get("createTime".toLowerCase())));
            DataHeadJO.put("CU", StringHelper.nullToEmpty(data.get("CU".toLowerCase())));
            DataHeadJO.put("number", StringHelper.nullToEmpty(data.get("number")));
            DataHeadJO.put("name", StringHelper.nullToEmpty(data.get("name")));
            DataHeadJO.put("browseGroup", StringHelper.nullToEmpty(data.get("browseGroup".toLowerCase())));
            DataHeadJO.put("usedStatus", StringHelper.nullToEmpty(data.get("usedStatus".toLowerCase())));
            DataHeadJO.put("version", StringHelper.nullToEmpty(data.get("version")));
            DataHeadJO.put("isInternalCompany", StringHelper.nullToEmpty(data.get("isInternalCompany".toLowerCase())));
            DataHeadJO.put("internalCompany", StringHelper.nullToEmpty(data.get("internalCompany".toLowerCase())));
            DataHeadJO.put("taxPayerType", StringHelper.nullToEmpty(data.get("taxPayerType".toLowerCase())));
            DataHeadJO.put("customerKind", StringHelper.nullToEmpty(data.get("customerKind".toLowerCase())));
            DataHeadJO.put("invoiceType", StringHelper.nullToEmpty(data.get("invoiceType".toLowerCase())));
            DataHeadJO.put("taxRegisterNo", StringHelper.nullToEmpty(data.get("taxRegisterNo".toLowerCase())));

            JSONArray DataEntries = new JSONArray();
            JSONObject DataEntry = new JSONObject();
            DataEntry.put("customerGroupStandard","customerGroupStandard");
            DataEntry.put("customerGroup",StringHelper.nullToEmpty(data.get("browseGroup".toLowerCase())));
            DataEntry.put("customerGroupFullName","");
            DataEntries.add(DataEntry);
            dataJO.put("DataEntries",DataEntries);
            dataJO.put("DataHead", DataHeadJO);
            JSONArray dataJA = new JSONArray();
            dataJA.add(dataJO);
            pushJO.put("data",dataJA);

            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("custom", "同步金蝶客户","phid:"+phid+"推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("custom", "同步金蝶客户","phid:"+phid+"返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){
                JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                JSONObject resultJO = rtndataJO.getJSONObject("result");
                if("0".equals(resultJO.getString("code"))){
                    //金蝶id  金蝶编码
                    JSONObject dataJ = resultJO.getJSONObject("data");
                    String easCode = dataJ.getString("number");
                    String easId = dataJ.getString("id");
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
                            fg3CustomfileMapper.update(null,updateWrapper);
                            //更新金蝶编码
                            UpdateWrapper updateEntWrapper = new UpdateWrapper();
                            updateEntWrapper.eq("phid", ent_id);
                            updateEntWrapper.set("user_eas_customcode",easCode);
                            updateEntWrapper.set("user_eas_customid",easId);
                            fg3EnterpriseMapper.update(null,updateEntWrapper);

                        } catch (Exception e) {
                            uipLog.info("pushdata","更新同步标记异常:",e.getMessage());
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
            return I8ResultUtil.error("接口异常:"+ex.getMessage());
        }
    }
}
