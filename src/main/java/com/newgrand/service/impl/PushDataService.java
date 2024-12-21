package com.newgrand.service.impl;

import ch.qos.logback.classic.Logger;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.utils.NccUtils;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.I8Request;
import com.newgrand.utils.i8util.I8ResultUtil;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @Author: zhanglixin
 * @Data: 2024/4/15 19:20
 * @Description: TODO
 */
@Service
public class PushDataService {

    private static Logger logger = (Logger) LoggerFactory.getLogger(PushDataService.class);

    @Autowired
    private HttpHelper httpHelper;

    @Autowired
    private UipLog uipLog;
    @Autowired
    private NccUtils nccUtils;
    @Autowired
    private PFormUipConfigMapper pFormUipConfigMapper;

    @Autowired
    private Pcm3CntProjbalMapper pcm3CntProjbalMapper;


    @Autowired
    private HrEpmMainMapper hrEpmMainMapper;

    @Autowired
    private Fc3PayBillMapper fc3PayBillMapper;

    @Autowired
    private I8Request i8Request;

    @Value("${i8.url}")
    private String i8Url;

    @Autowired
    private AttachmentRecordMapper attachmentRecordMapper;

    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    @Autowired
    private Fg3CustomfileMapper fg3CustomfileMapper;

    @Autowired
    private FgBankMapper fgBankMapper;

    @Autowired
    private Fg3SupplyfileMapper fg3SupplyfileMapper;

    @Autowired
    private Fg3UserMapper fg3UserMapper;

    public I8ReturnModel push(String jkdm, String phid) {
        try{
            uipLog.info("pushdata","产品参数:","jkdm:"+jkdm+",phid:"+phid);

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
            String dataUrl = pFormUIPConfig.getUUrl();
            String tabname = pFormUIPConfig.getUTabname();

            List<Map<String,Object>> queryMainList = pFormUipConfigMapper.getQueryData(mainQuery,phid);
            if(queryMainList==null||queryMainList.size()==0){
                return I8ResultUtil.success("该"+jkdm+"配置未查询到主表数据.");
                //return I8ResultUtil.error("该"+jkdm+"配置未查询到主表数据.");
            }
            //添加主表字段信息
            String pushData = "";
            Map<String, Object> mainFieldValue = queryMainList.get(0);
            List<Map<String,Object>> details = pFormUipConfigMapper.getQueryData(detailQuery,phid);
            if(details!=null&&details.size()>0){
                details.forEach(map -> map.remove("phid"));
                mainFieldValue.put("items",details);
            }
            //附件要特殊处理下
            if(!StringUtils.isEmpty(detailQuery3)){
                List<I8FileInfo> fileInfoList = pFormUipConfigMapper.getQueryFileData(detailQuery3,phid);
                if(fileInfoList!=null&&fileInfoList.size()>0){
                    JSONArray fileJA = new JSONArray();
                    for(I8FileInfo fileInfo:fileInfoList){
                        JSONObject fileJO = new JSONObject();
                        fileJO.put("url",i8Url+"/Xzgonglu/Attach/download/"+fileInfo.getAsr_code()+"/"+fileInfo.getAsr_table()+"/"+fileInfo.getAsr_attach_table()+"/"+fileInfo.getAsr_filename());
                        fileJO.put("name",fileInfo.getAsr_filename());
                        fileJA.add(fileJO);
                    }
                    mainFieldValue.put("fileList",fileJA);
                }
            }
            mainFieldValue.remove("phid");
            pushData = JSONObject.toJSONString(mainFieldValue);

            uipLog.info("pushdata","接口唯一标识:"+jkdm+"推送:",pushData);
            //
            /*
            StringEntity entity = new StringEntity(pushData, Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json"),
                    new BasicHeader("Authorization","Bearer "+access_token),
            };
            String rtnMsg = HttpHelper.Post(dataUrl,entity,headers);
            */
            String rtnMsg = nccUtils.PostMethod(dataUrl,pushData);
            uipLog.info("pushdata","接口唯一标识:"+jkdm+"推送地址:"+dataUrl,rtnMsg);
            if(JSONObject.isValid(rtnMsg)){
                JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
                if (rtnJO.getBooleanValue("success")) {
                    if(rtnJO.containsKey("data")){
                        JSONObject dataJO =rtnJO.getJSONObject("data");
                        String pk_bill = dataJO.getString("pk_bill");
                        String billno = dataJO.getString("billno");
                        ExecutorService executor = Executors.newCachedThreadPool();
                        // 提交任务到线程池
                        executor.execute(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Thread.sleep(8000);
                                    Date nowTime = new Date();
                                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    String pushTime = sdf.format(nowTime);
                                    String content = "";
                                    String userNcCode = "";
                                    String userNcPk = "";
                                    String userNcid = "";
                                    if(tabname.startsWith("p_form")){
                                        //pFormUipConfigMapper.updatePformTabInfoByPhid(tabname,phid,"1",pushTime,"推送成功");
                                    }else{
                                        //pFormUipConfigMapper.updateSystemTabInfoByPhid(tabname,phid,"1",pushTime,"推送成功");
                                    }
                                } catch (Exception e) {
                                    uipLog.info("pushdata","更新同步标记异常:",e.getMessage());
                                }
                            }
                        });
                        // 关闭线程池（这将导致线程池不再接受新任务，但会继续执行完已提交的任务）
                        executor.shutdown();
                    }

                    return I8ResultUtil.success("推送成功.");

                } else {
                    String errorMsg = rtnJO.getString("message");
                    return I8ResultUtil.error("推送返回错误:"+errorMsg);
                }
            }else {
                return I8ResultUtil.error("推送返回提示错误:"+rtnMsg);
            }

        }catch (Exception ex){
            return I8ResultUtil.error("推送接口异常:"+ex.getMessage());
        }

    }

}
