package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.model.I8ReturnModel;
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
import java.util.List;
import java.util.Map;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/2 14:17
 * @Description: TODO
 */
@Service
public class ProjectService {
    @Autowired
    private UipLog uipLog;

    @Autowired
    private UIPCommonMapper uipCommonMapper;

    @Autowired
    private EASTokenHelper easTokenHelper;

    @Value("${eas.url}")
    private String easUrl;

    public I8ReturnModel syncEas(String phid) {
        try{
            uipLog.info("project", "同步金蝶项目","phid:"+phid);
            List<Map<String,Object>> dataMap = uipCommonMapper.dynamicSql("select * from sec_dev_eas_project where phid="+phid);
            if(dataMap==null||dataMap.size()==0){
                return I8ResultUtil.error("phid:"+phid+";未查询到满足条件的数据.");
            }
            Map<String,Object> data = dataMap.get(0);
            JSONObject pushJO = new JSONObject();
            pushJO.put("api","BasedataFacade-importAsstTypeAct");

            JSONObject dataJO = new JSONObject();
            dataJO.put("number", StringHelper.nullToEmpty(data.get("number")));
            dataJO.put("name", StringHelper.nullToEmpty(data.get("name")));
            dataJO.put("group", StringHelper.nullToEmpty(data.get("group")));
            dataJO.put("company", StringHelper.nullToEmpty(data.get("company")));
            dataJO.put("parent", StringHelper.nullToEmpty(data.get("parent")));
            JSONArray dataJA = new JSONArray();
            dataJA.add(dataJO);
            pushJO.put("data",dataJA);

            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("project", "同步金蝶项目","phid:"+phid+"推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("project", "同步金蝶项目","phid:"+phid+"返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){
                return I8ResultUtil.success("推送成功.");
            }else{
                return I8ResultUtil.error("推送失败:"+rtnJO.getString("errMsg"));
            }
        }catch (Exception ex){
            return I8ResultUtil.error("接口异常:"+ex.getMessage());
        }
    }
}
