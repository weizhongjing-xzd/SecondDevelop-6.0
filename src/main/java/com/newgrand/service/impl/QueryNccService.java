package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.newgrand.mapper.PFormUipConfigMapper;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.PFormUipConfig;
import com.newgrand.utils.NccUtils;
import com.newgrand.utils.i8util.I8ResultUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class QueryNccService {

    @Autowired
    private UipLog uipLog;
    @Autowired
    private NccUtils nccUtils;
    @Autowired
    private PFormUipConfigMapper pFormUipConfigMapper;

    @Value("${my.task.cron}")
    private String cron;

    public I8ReturnModel query(String jkdm, String ncbillno, String nccpkorg){

        try{
            uipLog.info("querydata","产品参数:","jkdm:"+jkdm+",ncbillno:"+ncbillno+";nccpkorg="+nccpkorg);

            QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper = new QueryWrapper<>();
            pFormUipConfigQueryWrapper.eq("u_uid",jkdm);
            List<PFormUipConfig> pFormUIPConfigs = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper);
            if(pFormUIPConfigs==null||pFormUIPConfigs.size()==0){
                return I8ResultUtil.error("未查询到:"+jkdm+",相关取数配置信息.");
            }
            PFormUipConfig pFormUIPConfig = pFormUIPConfigs.get(0);

            String mainQuery = pFormUIPConfig.getUMainsql();
            String detailQuery = pFormUIPConfig.getUDetailsql();
            String detailQuery1 = pFormUIPConfig.getUDetailsql1();
            String detailQuery2 = pFormUIPConfig.getUDetailsql2();
            String detailQuery3 = pFormUIPConfig.getUDetailsql3();
            String dataUrl = pFormUIPConfig.getUUrl();//获取查询接口
            String tabname = pFormUIPConfig.getUTabname();

            String queryParams = "";
            Map<String, Object> mainFieldValue = new HashMap<>();
            mainFieldValue.put("pk_org",nccpkorg);
            //mainFieldValue.put("billdate",billdate);
            //mainFieldValue.put("yearmonth",yearmonth);
            mainFieldValue.put("billno",ncbillno);

            queryParams = JSONObject.toJSONString(mainFieldValue);
            uipLog.info("querydata","接口唯一标识:"+jkdm+"查询参数：",queryParams);

            String rtnMsg = nccUtils.PostMethod(dataUrl,queryParams);
            //uipLog.info("querydata","接口唯一标识:"+jkdm+"查询地址:"+dataUrl,"查询成功");
            uipLog.info("querydata","接口唯一标识:"+jkdm+"查询地址:"+dataUrl,rtnMsg);

            if(JSONObject.isValid(rtnMsg)){
                JSONObject jsonRtnMsg = JSONObject.parseObject(rtnMsg);
                if (jsonRtnMsg.getBooleanValue("success")) {
                    if(jsonRtnMsg.containsKey("data")){
                        JSONArray dataArray = jsonRtnMsg.getJSONArray("data");
                        if(dataArray != null){
                            JSONObject datajson = dataArray.getJSONObject(0);
                            String billstatus = datajson.getString("billstatus");
                            String approvestatus = datajson.getString("approvestatus");
                            String settleflag = datajson.getString("settleflag");

                            if (tabname.startsWith("p_form")) {
                                pFormUipConfigMapper.updatePFormQueryDataByBillno(tabname, ncbillno, billstatus,approvestatus,settleflag);
                            } else {
                                pFormUipConfigMapper.updateSystemQueryDataByBillno(tabname, ncbillno, billstatus,approvestatus,settleflag);
                            }

                        }
                    }
                }
                return I8ResultUtil.success("查询成功.");
            }else {
                return I8ResultUtil.error("查询返回提示错误:"+rtnMsg);
            }


        } catch (Exception ex) {
            return I8ResultUtil.error("查询接口异常:"+ex.getMessage());
        }
    }


    //每小时定时查
    @Scheduled(cron = "${my.task.cron}")
    public void queryAll() {
        String sql = "select * from glncc_hzcx";



    }
}
