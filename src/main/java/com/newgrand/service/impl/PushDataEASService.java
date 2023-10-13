package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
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

    @Autowired
    private Pcm3CntProjbalMapper pcm3CntProjbalMapper;

    @Autowired
    private EccLoanMapper eccLoanMapper;

    @Autowired
    private Fc3RecTakeMapper fc3RecTakeMapper;

    @Autowired
    private EccReimbursementMapper eccReimbursementMapper;

    @Autowired
    private EccPaybackMapper eccPaybackMapper;

    @Autowired
    private CgPayMMapper cgPayMMapper;

    @Autowired
    private EccReimburseDetialMapper eccReimburseDetialMapper;

    @Autowired
    private EccLoanDetailMapper eccLoanDetailMapper;

    @Autowired
    private Pcm3CntProjbalDMapper pcm3CntProjbalDMapper;

    @Autowired
    private CgPayDMapper cgPayDMapper;

    @Value("${eas.url}")
    private String easUrl;

    @Autowired
    private Fc3RecTakeService fc3RecTakeService;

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
            String detailQuery3 = pFormEasConfig.getUDetailsql3();
            String easapi = pFormEasConfig.getUEasapi();
            String tabname = pFormEasConfig.getUTabname();

            String easId = "";
            //针对重新送审的单据 需要先删除 再新增
            if("pcm3_cnt_projbal".equals(tabname)){
                Pcm3CntProjbal pcm3CntProjbal = pcm3CntProjbalMapper.selectById(phid);
                easId = pcm3CntProjbal.getUserEasId();
                if(!StringUtils.isEmpty(easId)){
                    //先调用删除接口
                    I8ReturnModel i8ReturnModel = uncheck(tabname,phid);
                    if(!i8ReturnModel.getIsOk()) return i8ReturnModel;
                }
            }else if("ecc_loan".equals(tabname)){
                EccLoan eccLoan = eccLoanMapper.selectById(phid);
                easId = eccLoan.getUserEasId();
                if(!StringUtils.isEmpty(easId)){
                    //先调用删除接口
                    I8ReturnModel i8ReturnModel = uncheck(tabname,phid);
                    if(!i8ReturnModel.getIsOk()) return i8ReturnModel;
                }
            }else if("ecc_reimbursement".equals(tabname)){
                EccReimbursement eccReimbursement = eccReimbursementMapper.selectById(phid);
                easId = eccReimbursement.getUserEasId();
                if(!StringUtils.isEmpty(easId)){
                    //先调用删除接口
                    I8ReturnModel i8ReturnModel = uncheck(tabname,phid);
                    if(!i8ReturnModel.getIsOk()) return i8ReturnModel;
                }
            }else if("fc3_rec_take".equals(tabname)){
                Fc3RecTake fc3RecTake = fc3RecTakeMapper.selectById(phid);
                easId = fc3RecTake.getUserEasId();
                if(!StringUtils.isEmpty(easId)){
                    //先调用删除接口
                    I8ReturnModel i8ReturnModel = uncheck(tabname,phid);
                    if(!i8ReturnModel.getIsOk()) return i8ReturnModel;
                }
            }else if("ecc_payback".equals(tabname)){
                EccPayback eccPayback = eccPaybackMapper.selectById(phid);
                easId = eccPayback.getUserEasId();
                if(!StringUtils.isEmpty(easId)){
                    //先调用删除接口
                    I8ReturnModel i8ReturnModel = uncheck(tabname,phid);
                    if(!i8ReturnModel.getIsOk()) return i8ReturnModel;
                }
            }else if("cg_pay_m".equals(tabname)){
                CgPayM cgPayM = cgPayMMapper.selectById(phid);
                easId = cgPayM.getUserEasId();
                if(!StringUtils.isEmpty(easId)){
                    //先调用删除接口
                    I8ReturnModel i8ReturnModel = uncheck(tabname,phid);
                    if(!i8ReturnModel.getIsOk()) return i8ReturnModel;
                }
            }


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
                    if (queryDetailList2 != null && queryDetailList2.size() > 0) {
                        if("ecc_loan".equals(tabname)){
                            //借款单推送金蝶
                            mainData.put("accountEntries",queryDetailList2);
                        }else if("ecc_reimbursement".equals(tabname)){
                            //费用报销单推送金蝶
                            mainData.put("loanEntries",queryDetailList2);
                        }
                        else{
                            //明细嵌套明细
                            int detailCount = queryDetailList.size();
                            for(int k=0;k<detailCount;k++){
                                Map<String, Object> map = queryDetailList.get(k);
                                List<Map<String, Object>> subEntries = queryDetailList2.stream().filter(item -> item.get("dtlphid") !=null && (item.get("dtlphid").toString()).equals(map.get("dtlphid").toString())).collect(Collectors.toList());
                                map.put("subEntries",subEntries);
                            }
                        }
                    }

                }

                if(!StringUtils.isEmpty(detailQuery3)){
                    List<Map<String, Object>> queryDetailList3 = pFormEasConfigMapper.getQueryDataForSql(detailQuery3+" and temp.phid='"+phid+"'");
                    if (queryDetailList3 == null || queryDetailList3.size() == 0) {
                        return I8ResultUtil.error("明细表3未查询到数据.");
                    }
                    if("ecc_reimbursement".equals(tabname)){
                        //费用报销单推送金蝶
                        mainData.put("accountEntries",queryDetailList3);
                    }
                }



                if("fc3_rec_take".equals(tabname)){
                    //收款认领推送金蝶
                    mainData.put("recEntries",queryDetailList);
                }else if("ecc_loan".equals(tabname)){
                    //借款单推送金蝶
                    mainData.put("expenseEntries",queryDetailList);
                }else if("ecc_payback".equals(tabname)){
                    //还款单推送金蝶
                    mainData.put("expenseEntries",queryDetailList);
                }else if("ecc_reimbursement".equals(tabname)){
                    //费用报销单推送金蝶
                    mainData.put("expenseEntries",queryDetailList);
                }
                else{
                    mainData.put("entries",queryDetailList);
                }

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
                //金蝶id  金蝶编码
                String data = resultJO.getString("id");
                String number = resultJO.getString("number");
                //更新同步标志
                new Thread(() -> {
                    try {
                        Thread.sleep(10000);
                        Date nowTime = new Date();
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                        String pushTime = sdf.format(nowTime);

                        //更新同步标志
                        UpdateWrapper updateWrapper = new UpdateWrapper();
                        updateWrapper.eq("phid", phid);
                        updateWrapper.set("user_push_eas_flag","1");
                        updateWrapper.set("user_push_eas_time",pushTime);
                        updateWrapper.set("user_eas_id",data);
                        if("pcm3_cnt_projbal".equals(tabname)){
                            pcm3CntProjbalMapper.update(null,updateWrapper);
                        }else if("ecc_loan".equals(tabname)){
                            eccLoanMapper.update(null,updateWrapper);
                        }else if("ecc_reimbursement".equals(tabname)){
                            eccReimbursementMapper.update(null,updateWrapper);
                        }else if("fc3_rec_take".equals(tabname)){
                            fc3RecTakeMapper.update(null,updateWrapper);
                        }else if("ecc_payback".equals(tabname)){
                            eccPaybackMapper.update(null,updateWrapper);
                        }else if("cg_pay_m".equals(tabname)){
                            cgPayMMapper.update(null,updateWrapper);
                        }


                    } catch (Exception e) {
                        uipLog.info("pushdata","更新同步标记异常:",e.getMessage());
                    }
                }).start();
                return I8ResultUtil.success("推送成功.");
            }else{
                if("fc3_rec_take".equals(tabname)){
                    //更新同步标志
                    new Thread(() -> {
                        try {
                            Thread.sleep(10000);
                            Date nowTime = new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String pushTime = sdf.format(nowTime);

                            //更新同步标志
                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("phid", phid);
                            updateWrapper.set("user_push_eas_flag","0");
                            updateWrapper.set("user_push_eas_time",pushTime);
                            updateWrapper.set("user_push_eas_msg",rtnJO.getString("errMsg"));
                            fc3RecTakeMapper.update(null,updateWrapper);


                        } catch (Exception e) {
                            uipLog.info("pushdata","更新同步标记异常:",e.getMessage());
                        }
                    }).start();
                }

                return I8ResultUtil.error("推送失败:"+rtnJO.getString("errMsg"));
            }
        }catch (Exception ex){
            return I8ResultUtil.error("推送异常:"+ex.getMessage());
        }
    }

    public I8ReturnModel check(String tabname, String phid) {
        try {
            uipLog.info("check", "审核接口","phid:" + phid+",tabname:"+tabname);
            String easId = "";
            String api = "";
            if("pcm3_cnt_projbal".equals(tabname)){
                Pcm3CntProjbal pcm3CntProjbal = pcm3CntProjbalMapper.selectById(phid);
                easId = pcm3CntProjbal.getUserEasId();
                api = "PayRequestFacade-audit";
            }else if("ecc_loan".equals(tabname)){
                EccLoan eccLoan = eccLoanMapper.selectById(phid);
                easId = eccLoan.getUserEasId();
                api = "DailyLoanFacade-audit";
            }else if("ecc_reimbursement".equals(tabname)){
                EccReimbursement eccReimbursement = eccReimbursementMapper.selectById(phid);
                easId = eccReimbursement.getUserEasId();
                api = "BizAccountFacade-audit";
            }else if("cg_pay_m".equals(tabname)){
                CgPayM cgPayM = cgPayMMapper.selectById(phid);
                easId = cgPayM.getUserEasId();
                api = "PayRequestFacade-audit";
            }else if("fc3_rec_take".equals(tabname)){
                //收款单审核时，先推送保融再推送金蝶,保融推送失败直接推送失败,返回失败消息,审核未成功;
                //推送保融成功 金蝶失败 也返回失败消息  审核未成功
                //重新审核  保融是进行的覆盖操作
                I8ReturnModel i8ReturnModel = fc3RecTakeService.syncMBS(phid);
                if(i8ReturnModel.getIsOk()){
                    return push("skrl_eas",phid);
                }else{
                    return i8ReturnModel;
                }
            }else if("ecc_payback".equals(tabname)){
                //还款单审核推送金蝶新增接口
                return push("fyhk",phid);
            }
            if(StringUtils.isEmpty(easId)){
                return I8ResultUtil.success("未推送过金蝶数据,无须调用金蝶审核接口.");
            }
            JSONObject pushJO = new JSONObject();
            pushJO.put("api",api);
            pushJO.put("data","[\""+easId+"\"]");
            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info(tabname, "同步金蝶审核","phid:" + phid+",推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info(tabname, "同步金蝶审核","phid:" + phid+",返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){

                return I8ResultUtil.success("审核成功");
            }else{
                String errMsg = rtnJO.getString("errMsg");
                if(errMsg.contains("不存在单据")||errMsg.contains("MissingRecord")){
                    return I8ResultUtil.success("审核成功");
                }
                return I8ResultUtil.error("返回:"+errMsg);
            }
        }catch (Exception ex){
            return I8ResultUtil.error("推送异常:"+ex.getMessage());
        }
    }

    public I8ReturnModel uncheck(String tabname, String phid) {
        try {
            uipLog.info("uncheck", "反审核接口","phid:" + phid+",tabname:"+tabname);
            String easId = "";
            String api = "";
            if("pcm3_cnt_projbal".equals(tabname)){
                Pcm3CntProjbal pcm3CntProjbal = pcm3CntProjbalMapper.selectById(phid);
                easId = pcm3CntProjbal.getUserEasId();
                api = "PayRequestFacade-unAuditAndDelete";
            }else if("ecc_loan".equals(tabname)){
                EccLoan eccLoan = eccLoanMapper.selectById(phid);
                easId = eccLoan.getUserEasId();
                api = "DailyLoanFacade-unAuditAndDelete";
            }else if("ecc_reimbursement".equals(tabname)){
                EccReimbursement eccReimbursement = eccReimbursementMapper.selectById(phid);
                easId = eccReimbursement.getUserEasId();
                api = "BizAccountFacade-unAuditAndDelete";
            }else if("cg_pay_m".equals(tabname)){
                CgPayM cgPayM = cgPayMMapper.selectById(phid);
                easId = cgPayM.getUserEasId();
                api = "PayRequestFacade-unAuditAndDelete";
            }else if("fc3_rec_take".equals(tabname)){
                Fc3RecTake fc3RecTake = fc3RecTakeMapper.selectById(phid);
                easId = fc3RecTake.getUserEasId();
                api = "ReceivingFacade-unRecToDelete";
            }else if("ecc_payback".equals(tabname)){
                EccPayback eccPayback = eccPaybackMapper.selectById(phid);
                easId = eccPayback.getUserEasId();
                api = "RePaymentFacade-unAuditAndDelete";
            }

            if(StringUtils.isEmpty(easId)){
                return I8ResultUtil.success("未推送过金蝶数据,无须调用金蝶反审核接口.");
            }
            JSONObject pushJO = new JSONObject();
            pushJO.put("api",api);
            pushJO.put("data","[\""+easId+"\"]");
            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info(tabname, "同步金蝶反审核","phid:" + phid+",推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info(tabname, "同步金蝶反审核","phid:" + phid+",返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){

                return I8ResultUtil.success("反审核成功");
            }else{
                String errMsg = rtnJO.getString("errMsg");
                if(errMsg.contains("不存在单据")||errMsg.contains("MissingRecord")){
                    return I8ResultUtil.success("反审核成功");
                }
                return I8ResultUtil.error("返回:"+errMsg);
            }
        }catch (Exception ex){
            return I8ResultUtil.error("推送异常:"+ex.getMessage());
        }
    }

    public I8ReturnModel queryBudget(String jkdm, String phid) {
        try {
            uipLog.info("queryBudget", "产品参数:", "jkdm:" + jkdm + ",phid:" + phid);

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
            String detailQuery3 = pFormEasConfig.getUDetailsql3();
            String easapi = pFormEasConfig.getUEasapi();
            String tabname = pFormEasConfig.getUTabname();

            String easId = "";
            //查询时业务报文和新增一致
            if("pcm3_cnt_projbal".equals(tabname)){
                easapi = "PayRequestFacade-queryBudget";
            }else if("ecc_loan".equals(tabname)){
                easapi = "DailyLoanFacade-queryBudget";
            }else if("ecc_reimbursement".equals(tabname)){
                easapi = "BizAccountFacade-queryBudget";
            }else if("fc3_rec_take".equals(tabname)){
                easapi = "";
            }else if("ecc_payback".equals(tabname)){
                easapi = "";
            }else if("cg_pay_m".equals(tabname)){
                easapi = "PayRequestFacade-queryBudget";
            }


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
                    if (queryDetailList2 != null && queryDetailList2.size() > 0) {
                        if("ecc_loan".equals(tabname)){
                            //借款单推送金蝶
                            mainData.put("accountEntries",queryDetailList2);
                        }else if("ecc_reimbursement".equals(tabname)){
                            //费用报销单推送金蝶
                            mainData.put("loanEntries",queryDetailList2);
                        }
                        else{
                            //明细嵌套明细
                            int detailCount = queryDetailList.size();
                            for(int k=0;k<detailCount;k++){
                                Map<String, Object> map = queryDetailList.get(k);
                                List<Map<String, Object>> subEntries = queryDetailList2.stream().filter(item -> item.get("dtlphid") !=null && (item.get("dtlphid").toString()).equals(map.get("dtlphid").toString())).collect(Collectors.toList());
                                map.put("subEntries",subEntries);
                            }
                        }
                    }
                }
                if(!StringUtils.isEmpty(detailQuery3)){
                    List<Map<String, Object>> queryDetailList3 = pFormEasConfigMapper.getQueryDataForSql(detailQuery3+" and temp.phid='"+phid+"'");
                    if (queryDetailList3 == null || queryDetailList3.size() == 0) {
                        return I8ResultUtil.error("明细表3未查询到数据.");
                    }
                    if("ecc_reimbursement".equals(tabname)){
                        //费用报销单推送金蝶
                        mainData.put("accountEntries",queryDetailList3);
                    }
                }
                if("fc3_rec_take".equals(tabname)){
                    //收款认领推送金蝶
                    mainData.put("recEntries",queryDetailList);
                }else if("ecc_loan".equals(tabname)){
                    //借款单推送金蝶
                    mainData.put("expenseEntries",queryDetailList);
                }else if("ecc_payback".equals(tabname)){
                    //还款单推送金蝶
                    mainData.put("expenseEntries",queryDetailList);
                }else if("ecc_reimbursement".equals(tabname)){
                    //费用报销单推送金蝶
                    mainData.put("expenseEntries",queryDetailList);
                }
                else{
                    mainData.put("entries",queryDetailList);
                }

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
            uipLog.info("queryBudget", "查询金蝶","jkdm:" + jkdm + ",phid:" + phid+",推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("queryBudget", "查询金蝶","jkdm:" + jkdm + ",phid:" + phid+",返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){
                JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                JSONArray resultJA = rtndataJO.getJSONArray("result");
                //金蝶id  金蝶编码
                Date nowTime = new Date();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String pushTime = sdf.format(nowTime);
                //更新同步预算数、实际数、余额
                int count = resultJA.size();
                for(int i=0;i<count;i++)
                {
                    JSONObject resultJO = resultJA.getJSONObject(i);
                    String budget = resultJO.getString("budget");//预算数
                    String actual = resultJO.getString("actual");//实际数
                    String balance = resultJO.getString("balance");//余额
                    //预算主体
                    JSONArray reqOrgUnit = resultJO.getJSONArray("reqOrgUnit");//["PjgAAAJS2RDM567U", "01011801", "RAJG润安建筑"]
                    String yszt = reqOrgUnit.getString(1);
                    //预算维度（含科目、项目等）
                    JSONArray reqItem = resultJO.getJSONArray("reqItem");//["Acc:CBZC.02.06.06", "其他支出（工程支出）,润安建筑公司", "Acc:CBZC.02.06.06,01D:167"],
                    String yswd = reqItem.getString(2);
                    String[] yswds = yswd.split(",");
                    String yskm = yswds[0].replace("Acc:","");
                    String ysxm = yswds[1].replace("01D:","");

                    if("pcm3_cnt_projbal".equals(tabname)){
                        UpdateWrapper updateWrapper = new UpdateWrapper();
                        updateWrapper.eq("pphid", phid);
                        updateWrapper.eq("user_yszt",yszt);
                        updateWrapper.eq("user_ysxm",ysxm);
                        updateWrapper.eq("user_yskm",yskm);
                        updateWrapper.set("user_ysyss",budget);
                        updateWrapper.set("user_yssjs",actual);
                        updateWrapper.set("user_ysye",balance);
                        pcm3CntProjbalDMapper.update(null,updateWrapper);
                    }else if("ecc_loan".equals(tabname)){
                        //借款单
                        UpdateWrapper updateWrapper = new UpdateWrapper();
                        updateWrapper.eq("phid_mst", phid);
                        updateWrapper.eq("user_yszt",yszt);
                        updateWrapper.eq("user_ysxm",ysxm);
                        updateWrapper.eq("user_yskm",yskm);
                        updateWrapper.set("user_ysyss",budget);
                        updateWrapper.set("user_yssjs",actual);
                        updateWrapper.set("user_ysye",balance);
                        eccLoanDetailMapper.update(null,updateWrapper);
                    }else if("ecc_reimbursement".equals(tabname)){
                        //费用报销单 更新明细
                        UpdateWrapper updateWrapper = new UpdateWrapper();
                        updateWrapper.eq("phid_mst", phid);
                        updateWrapper.eq("user_yszt",yszt);
                        updateWrapper.eq("user_ysxm",ysxm);
                        updateWrapper.eq("user_yskm",yskm);
                        updateWrapper.set("user_ysyss",budget);
                        updateWrapper.set("user_yssjs",actual);
                        updateWrapper.set("user_ysye",balance);
                        eccReimburseDetialMapper.update(null,updateWrapper);
                    }else if("fc3_rec_take".equals(tabname)){

                    }else if("ecc_payback".equals(tabname)){

                    }else if("cg_pay_m".equals(tabname)){
                        UpdateWrapper updateWrapper = new UpdateWrapper();
                        updateWrapper.eq("pphid", phid);
                        updateWrapper.eq("user_yszt",yszt);
                        updateWrapper.eq("user_ysxm",ysxm);
                        updateWrapper.eq("user_yskm",yskm);
                        updateWrapper.set("user_ysyss",budget);
                        updateWrapper.set("user_yssjs",actual);
                        updateWrapper.set("user_ysye",balance);
                        cgPayDMapper.update(null,updateWrapper);
                    }
                }
                return I8ResultUtil.success("查询成功.");
            }else{
                return I8ResultUtil.error("查询失败:"+rtnJO.getString("errMsg"));
            }
        }catch (Exception ex){
            return I8ResultUtil.error("查询异常:"+ex.getMessage());
        }
    }
}
