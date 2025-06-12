package com.newgrand.service.impl;

import ch.qos.logback.classic.Logger;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.service.AttachmentService;
import com.newgrand.utils.NccUtils;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.HttpsHelper;
import com.newgrand.utils.i8util.I8Request;
import com.newgrand.utils.i8util.I8ResultUtil;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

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

    @Value("${ncc.yxUrl}")
    private String yxUrl;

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

    @Autowired
    private AttachmentService attachmentService;

    @Value("${my.task.pushCron}")
    private String pushCron;
    // 读取配置开关（默认false）
    @Value("${my.task.enabled:false}")
    private boolean taskEnabled;

    @Autowired
    private GlnccHztsMapper glnccHztsMapper;


    public I8ReturnModel push(String jkdm, String phid, String nccbillno, String nccpkorg, String queryurl) {
        try {
            uipLog.info("pushdata", "产品参数:", "jkdm:" + jkdm + ",phid:" + phid);
            uipLog.info("pushdata", "推送前查询参数:", "ncc单据编码:" + nccbillno + ",ncc组织:" + nccpkorg + ",查询接口标识:" + queryurl);

            //参数不为空时查询
            if (nccbillno != null && !nccbillno.isEmpty() && nccpkorg != null && !nccpkorg.isEmpty()) {
                QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper1 = new QueryWrapper<>();
                pFormUipConfigQueryWrapper1.eq("u_uid", queryurl);
                List<PFormUipConfig> pFormUIPConfigs1 = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper1);
                if (pFormUIPConfigs1 == null || pFormUIPConfigs1.size() == 0) {
                    return I8ResultUtil.error("未查询到:" + queryurl + ",相关取数配置信息.");
                }
                PFormUipConfig pFormUIPConfig1 = pFormUIPConfigs1.get(0);

                String dataUrl1 = pFormUIPConfig1.getUUrl();

                String queryParams = "";
                Map<String, Object> mainFieldValue1 = new HashMap<>();
                mainFieldValue1.put("pk_org", nccpkorg);
                //mainFieldValue.put("billdate",billdate);
                //mainFieldValue.put("yearmonth",yearmonth);
                mainFieldValue1.put("billno", nccbillno);
                queryParams = JSONObject.toJSONString(mainFieldValue1);

                String rtnMsg = nccUtils.PostMethod(dataUrl1, queryParams);
                uipLog.info("pushdata", "推送前查询返回信息:", rtnMsg);

                JSONObject jsonRtnMsg = JSONObject.parseObject(rtnMsg);
                if (jsonRtnMsg.getBooleanValue("success")) {
                    if (jsonRtnMsg.containsKey("data")) {
                        JSONArray dataArray = jsonRtnMsg.getJSONArray("data");
                        if (dataArray != null && !dataArray.isEmpty()) {
                            uipLog.info("pushdata", "推送前查询返回data信息:", String.valueOf(dataArray));
                            return I8ResultUtil.error("请先删除NC单据，再点推送按钮");
                        }
                    }
                }
            }

            QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper = new QueryWrapper<>();
            pFormUipConfigQueryWrapper.eq("u_uid", jkdm);
            List<PFormUipConfig> pFormUIPConfigs = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper);
            if (pFormUIPConfigs == null || pFormUIPConfigs.size() == 0) {
                return I8ResultUtil.error("未查询到:" + jkdm + ",相关取数配置信息.");
            }
            PFormUipConfig pFormUIPConfig = pFormUIPConfigs.get(0);

            String mainQuery = pFormUIPConfig.getUMainsql();
            String detailQuery = pFormUIPConfig.getUDetailsql();
            String detailQuery1 = pFormUIPConfig.getUDetailsql1();
            String detailQuery2 = pFormUIPConfig.getUDetailsql2();
            String detailQuery3 = pFormUIPConfig.getUDetailsql3();
            String dataUrl = pFormUIPConfig.getUUrl();
            String tabname = pFormUIPConfig.getUTabname();


            List<Map<String, Object>> queryMainList = pFormUipConfigMapper.getQueryData(mainQuery, phid);
            if (queryMainList == null || queryMainList.isEmpty()) {
                return I8ResultUtil.success("该" + jkdm + "配置未查询到主表数据.");
                //return I8ResultUtil.error("该"+jkdm+"配置未查询到主表数据.");
            }
/*            if (queryMainList.get(0).get("xh") != null) {
                queryMainList = pFormUipConfigMapper.getQueryData(mainQuery, phid);
            }*/

            String pushData = "";

            //处理其他接口标识的推送数据格式
            //添加主表字段信息
            Map<String, Object> mainFieldValue = queryMainList.get(0);

            List<Map<String, Object>> details = pFormUipConfigMapper.getQueryData(detailQuery, phid);
            /*if (!details.isEmpty() || queryMainList.get(0).get("xh") != null) {
                details = pFormUipConfigMapper.getQueryData(detailQuery, phid);
            }*/

            //uipLog.info("pushdata","接口唯一标识:"+jkdm+"推送:", details.toString());
            if (details != null && !details.isEmpty()) {
                details.forEach(map -> map.remove("phid"));
                mainFieldValue.put("items", details);
            }

            mainFieldValue.remove("phid");
            pushData = JSONObject.toJSONString(mainFieldValue);

            uipLog.info("pushdata", "接口唯一标识:" + jkdm + "推送:", pushData);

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
            String rtnMsg = nccUtils.PostMethod(dataUrl, pushData);
            if (rtnMsg.length() > 8000) {
                uipLog.info("pushdata", "接口唯一标识:" + jkdm + "推送地址:" + dataUrl, "推送数据超长");
            }
            uipLog.info("pushdata", "接口唯一标识:" + jkdm + "推送地址:" + dataUrl, rtnMsg);
            if (JSONObject.isValid(rtnMsg)) {
                JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
                if (rtnJO.getBooleanValue("success")) {
                    if (rtnJO.containsKey("data")) {
                        JSONObject dataJO = rtnJO.getJSONObject("data");
                        String userNcpkBill = dataJO.getString("pk_bill");
                        String userNcBillno = dataJO.getString("billno");
                        ExecutorService executor = Executors.newCachedThreadPool();
                        // 提交任务到线程池
                        executor.execute(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Thread.sleep(3000);
                                    Date nowTime = new Date();
                                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    String pushTime = sdf.format(nowTime);
                                    String content = "";
                                    if (tabname.startsWith("p_form")) {
                                        pFormUipConfigMapper.updatePformTabInfoByPhid(tabname, phid, "1", pushTime, "推送成功", userNcpkBill, userNcBillno);
                                    } else {
                                        pFormUipConfigMapper.updateSystemTabInfoByPhid(tabname, phid, "1", pushTime, "推送成功", userNcpkBill, userNcBillno);
                                    }

                                    //上传影像资料数据
                                    //附件要特殊处理下
                                    if (!StringUtils.isEmpty(detailQuery3)) {
                                        List<I8FileInfo> fileInfoList = pFormUipConfigMapper.getQueryFileData(detailQuery3, phid);
                                        if (fileInfoList != null && fileInfoList.size() > 0) {
                                            JSONArray fileJA = new JSONArray();
                                            Header[] headers = new BasicHeader[]{
                                                    new BasicHeader("Content-type", "application/json")
                                            };

                                            for (I8FileInfo fileInfo : fileInfoList) {
                                                String asr_code = fileInfo.getAsr_code();
                                                String asr_table = fileInfo.getAsr_table();
                                                String asr_attach_table = fileInfo.getAsr_attach_table();
                                                String asr_filename = fileInfo.getAsr_filename();
                                                //uipLog.info("pushdata","上传影像系统返回","推送asr_code:"+asr_code+";fileName:"+asr_filename+";asr_table:"+asr_table+";asr_attach_table:"+asr_attach_table);
                                                //获取文件
                                                String fileData = attachmentService.GetFile(asr_code, asr_table, asr_attach_table, asr_filename);
                                                JSONObject fileJO = new JSONObject();
                                                fileJO.put("fileName", asr_filename);
                                                fileJO.put("businessSerialNo", userNcpkBill);
                                                fileJO.put("source", "XZD");
                                                //uipLog.info("pushdata","上传影像系统返回","推送:"+userNcpkBill+";fileName:"+asr_filename+";contents:"+fileData.length());
                                                //BASE64Decoder decoder = new BASE64Decoder();
                                                //byte[] bytes =  decoder.decodeBuffer(fileData);
                                                fileJO.put("contents", fileData);//Arrays.toString(bytes)
                                                //上传文件
                                                StringEntity stringEntityFile = new StringEntity(fileJO.toJSONString(), "UTF-8");
                                                String rtnMsgFile = HttpsHelper.Post(yxUrl + "/imageUploadServices/imagesByOthers", stringEntityFile, headers);
                                                uipLog.info("pushdata", "上传影像系统返回", "推送:" + userNcpkBill + ";返回:" + rtnMsgFile);
                                            }
                                        }
                                    }

                                } catch (Exception e) {
                                    uipLog.info("pushdata", "更新同步标记异常:", e.getMessage());
                                }
                            }
                        });
                        // 关闭线程池（这将导致线程池不再接受新任务，但会继续执行完已提交的任务）
                        executor.shutdown();
                    }

                    return I8ResultUtil.success("推送成功.");
                } else {
                    Date nowTime = new Date();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String pushTime = sdf.format(nowTime);
                    String content = "";
                    String pushmsg = rtnJO.getString("message");
                    if (tabname.startsWith("p_form")) {
                        pFormUipConfigMapper.updatePformTabInfoByPhid(tabname, phid, "2", pushTime, "推送失败：" + pushmsg, null, null);
                    } else {
                        pFormUipConfigMapper.updateSystemTabInfoByPhid(tabname, phid, "2", pushTime, "推送失败：" + pushmsg, null, null);
                    }
                    String errorMsg = rtnJO.getString("message");
                    return I8ResultUtil.error("推送返回错误:" + errorMsg);
                }
            } else {
                return I8ResultUtil.error("推送返回提示错误:" + rtnMsg);
            }

        } catch (Exception ex) {
            return I8ResultUtil.error("推送接口异常:" + ex.getMessage());
        }

    }

    public I8ReturnModel pushXz(String jkdm, String phid, String nccbillno, String nccpkorg, String queryurl) {
        try {
            uipLog.info("pushdata", "产品参数:", "jkdm:" + jkdm + ",phid:" + phid);
            uipLog.info("pushdata", "推送前查询参数:", "ncc单据编码:" + nccbillno + ",ncc组织:" + nccpkorg + ",查询接口标识:" + queryurl);

            /*
            //参数不为空时查询
            if (!nccbillno.isEmpty() && !nccpkorg.isEmpty()) {
                QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper1 = new QueryWrapper<>();
                pFormUipConfigQueryWrapper1.eq("u_uid", queryurl);
                List<PFormUipConfig> pFormUIPConfigs1 = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper1);
                if (pFormUIPConfigs1 == null || pFormUIPConfigs1.size() == 0) {
                    return I8ResultUtil.error("未查询到:" + queryurl + ",相关取数配置信息.");
                }
                PFormUipConfig pFormUIPConfig1 = pFormUIPConfigs1.get(0);

                String dataUrl1 = pFormUIPConfig1.getUUrl();

                String queryParams = "";
                Map<String, Object> mainFieldValue1 = new HashMap<>();
                mainFieldValue1.put("pk_org", nccpkorg);
                //mainFieldValue.put("billdate",billdate);
                //mainFieldValue.put("yearmonth",yearmonth);
                mainFieldValue1.put("billno", nccbillno);
                queryParams = JSONObject.toJSONString(mainFieldValue1);

                String rtnMsg = nccUtils.PostMethod(dataUrl1, queryParams);
                uipLog.info("pushdata", "推送前查询返回信息:", rtnMsg);

                JSONObject jsonRtnMsg = JSONObject.parseObject(rtnMsg);
                if (jsonRtnMsg.getBooleanValue("success")) {
                    if (jsonRtnMsg.containsKey("data")) {
                        JSONArray dataArray = jsonRtnMsg.getJSONArray("data");
                        if (dataArray != null && !dataArray.isEmpty()) {
                            uipLog.info("pushdata", "推送前查询返回data信息:", String.valueOf(dataArray));
                            return I8ResultUtil.error("请先删除NC单据，再点推送按钮");
                        }
                    }
                }
            }
            */

            QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper = new QueryWrapper<>();
            pFormUipConfigQueryWrapper.eq("u_uid", jkdm);
            List<PFormUipConfig> pFormUIPConfigs = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper);
            if (pFormUIPConfigs == null || pFormUIPConfigs.isEmpty()) {
                return I8ResultUtil.error("未查询到:" + jkdm + ",相关取数配置信息.");
            }
            PFormUipConfig pFormUIPConfig = pFormUIPConfigs.get(0);

            String mainQuery = pFormUIPConfig.getUMainsql();
            String detailQuery = pFormUIPConfig.getUDetailsql();
            String detailQuery1 = pFormUIPConfig.getUDetailsql1();
            String detailQuery2 = pFormUIPConfig.getUDetailsql2();
            String detailQuery3 = pFormUIPConfig.getUDetailsql3();
            String dataUrl = pFormUIPConfig.getUUrl();
            String tabname = pFormUIPConfig.getUTabname();


            List<Map<String, Object>> queryMainList = pFormUipConfigMapper.getQueryData(mainQuery, phid);
            if (queryMainList == null || queryMainList.isEmpty()) {
                return I8ResultUtil.success("该" + jkdm + "配置未查询到主表数据.");
                //return I8ResultUtil.error("该"+jkdm+"配置未查询到主表数据.");
            }
/*            if (queryMainList.get(0).get("xh") != null) {
                queryMainList = pFormUipConfigMapper.getQueryData(mainQuery, phid);
            }*/

            String pushData = "";
            if (Objects.equals(jkdm, "xzjtd")) {
                //仅作为薪资计提单的推送数据格式
                Map<String, Object> mainFieldValueXz = queryMainList.get(0);
                List<Map<String, Object>> detailsXz = pFormUipConfigMapper.getQueryData(detailQuery, phid);
/*                if (!detailsXz.isEmpty() && queryMainList.get(0).get("xh") != null) {
                    detailsXz = pFormUipConfigMapper.getQueryData(detailQuery, phid);
                }*/

                List<Map<String, Object>> xzPushBody = new ArrayList<>();
                if (detailsXz != null && !detailsXz.isEmpty()) {
                    detailsXz.forEach(map -> {
                        map.remove("phid");
                        Map<String, Object> bodyItem = new HashMap<>();
                        bodyItem.put("data", map);
                        xzPushBody.add(bodyItem);
                    });
                }

                Map<String, Object> xzPushData = new HashMap<>();
                mainFieldValueXz.remove("phid");
                xzPushData.put("header", mainFieldValueXz);
                xzPushData.put("body", xzPushBody);

                Map<String, Object> mainfield = new HashMap<>();
                mainfield.put("otscode", "kkncc");
                mainfield.put("data", xzPushData);

                pushData = JSONObject.toJSONString(mainfield);

            }

            uipLog.info("pushdata", "接口唯一标识:" + jkdm + "推送:", pushData);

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
            String rtnMsg = nccUtils.PostMethod(dataUrl, pushData);
            if (rtnMsg.length() > 8000) {
                uipLog.info("pushdata", "接口唯一标识:" + jkdm + "推送地址:" + dataUrl, "推送数据超长");
            }
            uipLog.info("pushdata", "接口唯一标识:" + jkdm + "推送地址:" + dataUrl, rtnMsg);
            if (JSONObject.isValid(rtnMsg)) {
                JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
                if (rtnJO.getBooleanValue("success")) {
                    if (rtnJO.containsKey("data")) {
                        JSONObject dataJO = rtnJO.getJSONObject("data");
                        String userNcpkBill = dataJO.getString("billid");
                        String userNcBillno = dataJO.getString("billno");
                        ExecutorService executor = Executors.newCachedThreadPool();
                        // 提交任务到线程池
                        executor.execute(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Thread.sleep(3000);
                                    Date nowTime = new Date();
                                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    String pushTime = sdf.format(nowTime);
                                    String content = "";
                                    if (tabname.startsWith("p_form")) {
                                        pFormUipConfigMapper.updatePformTabInfoByPhid(tabname, phid, "1", pushTime, "推送成功", userNcpkBill, userNcBillno);
                                    } else {
                                        pFormUipConfigMapper.updateSystemTabInfoByPhid(tabname, phid, "1", pushTime, "推送成功", userNcpkBill, userNcBillno);
                                    }

                                    //上传影像资料数据
                                    //附件要特殊处理下
                                    if (!StringUtils.isEmpty(detailQuery3)) {
                                        List<I8FileInfo> fileInfoList = pFormUipConfigMapper.getQueryFileData(detailQuery3, phid);
                                        if (fileInfoList != null && fileInfoList.size() > 0) {
                                            JSONArray fileJA = new JSONArray();
                                            Header[] headers = new BasicHeader[]{
                                                    new BasicHeader("Content-type", "application/json")
                                            };

                                            for (I8FileInfo fileInfo : fileInfoList) {
                                                String asr_code = fileInfo.getAsr_code();
                                                String asr_table = fileInfo.getAsr_table();
                                                String asr_attach_table = fileInfo.getAsr_attach_table();
                                                String asr_filename = fileInfo.getAsr_filename();
                                                //uipLog.info("pushdata","上传影像系统返回","推送asr_code:"+asr_code+";fileName:"+asr_filename+";asr_table:"+asr_table+";asr_attach_table:"+asr_attach_table);
                                                //获取文件
                                                String fileData = attachmentService.GetFile(asr_code, asr_table, asr_attach_table, asr_filename);
                                                JSONObject fileJO = new JSONObject();
                                                fileJO.put("fileName", asr_filename);
                                                fileJO.put("businessSerialNo", userNcpkBill);
                                                fileJO.put("source", "XZD");
                                                //uipLog.info("pushdata","上传影像系统返回","推送:"+userNcpkBill+";fileName:"+asr_filename+";contents:"+fileData.length());
                                                //BASE64Decoder decoder = new BASE64Decoder();
                                                //byte[] bytes =  decoder.decodeBuffer(fileData);
                                                fileJO.put("contents", fileData);//Arrays.toString(bytes)
                                                //上传文件
                                                StringEntity stringEntityFile = new StringEntity(fileJO.toJSONString(), "UTF-8");
                                                String rtnMsgFile = HttpsHelper.Post(yxUrl + "/imageUploadServices/imagesByOthers", stringEntityFile, headers);
                                                uipLog.info("pushdata", "上传影像系统返回", "推送:" + userNcpkBill + ";返回:" + rtnMsgFile);
                                            }
                                        }
                                    }

                                } catch (Exception e) {
                                    uipLog.info("pushdata", "更新同步标记异常:", e.getMessage());
                                }
                            }
                        });
                        // 关闭线程池（这将导致线程池不再接受新任务，但会继续执行完已提交的任务）
                        executor.shutdown();
                    }

                    return I8ResultUtil.success("推送成功.");
                } else {
                    Date nowTime = new Date();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String pushTime = sdf.format(nowTime);
                    String content = "";
                    String pushmsg = rtnJO.getString("message");
                    if (tabname.startsWith("p_form")) {
                        pFormUipConfigMapper.updatePformTabInfoByPhid(tabname, phid, "2", pushTime, "推送失败：" + pushmsg, null, null);
                    } else {
                        pFormUipConfigMapper.updateSystemTabInfoByPhid(tabname, phid, "2", pushTime, "推送失败：" + pushmsg, null, null);
                    }
                    String errorMsg = rtnJO.getString("message");
                    return I8ResultUtil.error("推送返回错误:" + errorMsg);
                }
            } else {
                return I8ResultUtil.error("推送返回提示错误:" + rtnMsg);
            }

        } catch (Exception ex) {
            return I8ResultUtil.error("推送接口异常:" + ex.getMessage());
        }

    }

    @Scheduled(cron = "${my.task.pushCron}")
    public I8ReturnModel pushAll() {
        if (!taskEnabled) {
            uipLog.info("pushAllData", "定时任务已禁用", "跳过本次执行");
            return I8ResultUtil.success("定时任务已禁用");
        }

        List<GlnccHzts> glnccHztsList = glnccHztsMapper.selectAll();
        int total = glnccHztsList.size();
        if (total == 0) {
            //uipLog.info("pushAllData", "无待推送数据", "");
            return I8ResultUtil.success("无待推送数据");
        }

        int maxThreads = Math.min(10, total);
        ExecutorService executor = Executors.newFixedThreadPool(maxThreads);
        CountDownLatch latch = new CountDownLatch(total);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (GlnccHzts e : glnccHztsList) {
            executor.submit(() -> {
                try {
                    String jkdm = e.getUser_jkbs();
                    String phid = String.valueOf(e.getPhid());

//                    // 置空 nccbillno、nccpkorg、queryurl
                    I8ReturnModel result = this.push(jkdm, phid, "", "", "");

                    if (Objects.equals(result.getCode(), "0")) {
                        successCount.incrementAndGet();
                        //uipLog.info("pushAllData", "推送成功", "phid=" + phid + ", msg=" + result.getMessage());
                    } else {
                        failCount.incrementAndGet();
                        uipLog.info("pushAllData", "推送失败", "phid=" + phid + ", msg=" + result.getMessage());
                    }
                } catch (Exception ex) {
                    failCount.incrementAndGet();
                    uipLog.info("pushAllData", "异常", "phid=" + e.getPhid() + ", 错误: " + ex.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            latch.await(); // 等待所有线程执行完
            executor.shutdown();
            //uipLog.info("pushAllData", "定时任务完成", "总任务数：" + total);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            uipLog.info("pushAllData", "等待线程中断", e.getMessage());
        }

        return I8ResultUtil.success("执行完成，共：" + total + " 条，成功：" + successCount.get() + " 条，失败：" + failCount.get() + " 条。");
    }


}
