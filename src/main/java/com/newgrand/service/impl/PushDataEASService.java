package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.PFormEasConfigMapper;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.PFormEasConfig;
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

import java.io.IOException;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/9 21:38
 * @Description: TODO
 */
@Service
public class PushDataEASService {

    @Autowired
    private UipLog uipLog;

    @Autowired
    private PFormEasConfigMapper pFormEasConfigMapper;

    @Autowired
    private UIPCommonMapper uipCommonMapper;

    @Autowired
    private EASTokenHelper easTokenHelper;

    @Value("${eas.url}")
    private String easUrl;

    public I8ReturnModel push(String jkdm, String phid) throws IOException {
        try {
            uipLog.info("pushdata", "产品参数:", "jkdm:" + jkdm + ",phid:" + phid);

            QueryWrapper<PFormEasConfig> pFormEasConfigQueryWrapper = new QueryWrapper<>();
            pFormEasConfigQueryWrapper.eq("u_uid", jkdm);
            List<PFormEasConfig> pFormEasConfigList = pFormEasConfigMapper.selectList(pFormEasConfigQueryWrapper);
            if (pFormEasConfigList == null || pFormEasConfigList.size() == 0) {
                return I8ResultUtil.error("未查询到:" + jkdm + ",相关取数配置信息.");
            }
            PFormEasConfig pFormEasConfig = pFormEasConfigList.get(0);

            String mainQuery = pFormEasConfig.getUMainsql();
            String detailQuery = pFormEasConfig.getUDetailsql();
            String detailQuery2 = pFormEasConfig.getUDetailsql2();
            String easapi = pFormEasConfig.getUEasapi();
            String tabname = pFormEasConfig.getUTabname();


            List<Map<String, Object>> queryMainList = pFormEasConfigMapper.getQueryDataForSql(mainQuery+" and temp.phid='"+phid+"'");
            if (queryMainList == null || queryMainList.size() == 0) {
                return I8ResultUtil.error("主表未查询到数据.");
            }

            JSONObject pushJO = new JSONObject();
            pushJO.put("api",easapi);
            Map<String,Object> mainData = queryMainList.get(0);

            if(!StringUtils.isEmpty(detailQuery)){
                List<Map<String, Object>> queryDetailList = pFormEasConfigMapper.getQueryDataForSql(detailQuery+" and temp.phid='"+phid+"'");
                if (queryDetailList == null || queryDetailList.size() == 0) {
                    return I8ResultUtil.error("明细未查询到数据.");
                }
                //子明细内容
                if(!StringUtils.isEmpty(detailQuery2)){
                    List<Map<String, Object>> queryDetailList2 = pFormEasConfigMapper.getQueryDataForSql(detailQuery2+" and temp.phid='"+phid+"'");
                    if (queryDetailList2 == null || queryDetailList2.size() == 0) {
                        return I8ResultUtil.error("明细表2未查询到数据.");
                    }
                    int detailCount = queryDetailList.size();
                    for(int k=0;k<detailCount;k++){
                        Map<String, Object> map = queryDetailList.get(k);
                        List<Map<String, Object>> subEntries = queryDetailList2.stream().filter(item -> item.get("dtlphid") !=null && (item.get("dtlphid").toString()).equals(map.get("dtlphid").toString())).collect(Collectors.toList());
                        map.put("subEntries",subEntries);
                    }
                }
                mainData.put("entries",queryDetailList);
            }

            JSONArray dataJA = new JSONArray();
            dataJA.add(mainData);
            pushJO.put("data",dataJA);

            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("pushdata", "同步金蝶","jkdm:" + jkdm + ",phid:" + phid+",推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("pushdata", "同步金蝶","jkdm:" + jkdm + ",phid:" + phid+",返回:"+rtnMsg);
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
                            updateWrapper.set("user_eas_code",easCode);
                            updateWrapper.set("user_eas_id",easId);
                            //projectTableMapper.update(null,updateWrapper);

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
            return I8ResultUtil.error("推送异常:"+ex.getMessage());
        }
    }
}
