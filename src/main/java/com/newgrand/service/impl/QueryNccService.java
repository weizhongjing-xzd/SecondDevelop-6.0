package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.newgrand.mapper.GlnccHzcxMapper;
import com.newgrand.mapper.PFormUipConfigMapper;
import com.newgrand.model.GlnccHzcx;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.PFormUipConfig;
import com.newgrand.utils.NccUtils;
import com.newgrand.utils.i8util.I8ResultUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class QueryNccService {

    @Autowired
    private UipLog uipLog;
    @Autowired
    private NccUtils nccUtils;
    @Autowired
    private PFormUipConfigMapper pFormUipConfigMapper;
    @Autowired
    private GlnccHzcxMapper glnccHzcxMapper;

    @Value("${my.task.queryCron}")
    private String queryCron;
    // 读取配置开关（默认false）
    @Value("${my.task.enabled:false}")
    private boolean taskEnabled;

    public I8ReturnModel query(String jkdm, String ncbillno, String nccpkorg) {

        try {
            uipLog.info("querydata", "产品参数:", "jkdm:" + jkdm + ",ncbillno:" + ncbillno + ";nccpkorg=" + nccpkorg);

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
            String dataUrl = pFormUIPConfig.getUUrl();//获取查询接口
            String tabname = pFormUIPConfig.getUTabname();

            String queryParams = "";
            Map<String, Object> mainFieldValue = new HashMap<>();
            mainFieldValue.put("pk_org", nccpkorg);
            //mainFieldValue.put("billdate",billdate);
            //mainFieldValue.put("yearmonth",yearmonth);
            mainFieldValue.put("billno", ncbillno);

            queryParams = JSONObject.toJSONString(mainFieldValue);
            uipLog.info("querydata", "接口唯一标识:" + jkdm + "查询参数：", queryParams);

            String rtnMsg = nccUtils.PostMethod(dataUrl, queryParams);
            //uipLog.info("querydata","接口唯一标识:"+jkdm+"查询地址:"+dataUrl,"查询成功");
            uipLog.info("querydata", "接口唯一标识:" + jkdm + "查询地址:" + dataUrl, rtnMsg);

            if (JSONObject.isValid(rtnMsg)) {
                JSONObject jsonRtnMsg = JSONObject.parseObject(rtnMsg);
                if (jsonRtnMsg.getBooleanValue("success")) {
                    if (jsonRtnMsg.containsKey("data")) {
                        JSONArray dataArray = jsonRtnMsg.getJSONArray("data");
                        if (dataArray != null || !dataArray.isEmpty()) {
                            JSONObject datajson = dataArray.getJSONObject(0);
                            String billstatus = datajson.getString("billstatus");
                            String approvestatus = datajson.getString("approvestatus");
                            String settleflag = datajson.getString("settleflag");

                            if (tabname.startsWith("p_form")) {
                                pFormUipConfigMapper.updatePFormQueryDataByBillno(tabname, ncbillno, billstatus, approvestatus, settleflag);
                            } else {
                                pFormUipConfigMapper.updateSystemQueryDataByBillno(tabname, ncbillno, billstatus, approvestatus, settleflag);
                            }

                        }
                    }
                }
                return I8ResultUtil.success("查询成功.");
            } else {
                return I8ResultUtil.error("查询返回提示错误:" + rtnMsg);
            }


        } catch (Exception ex) {
            return I8ResultUtil.error("查询接口异常:" + ex.getMessage());
        }
    }


    //每小时定时查询
    @Scheduled(cron = "${my.task.queryCron}")
    public I8ReturnModel queryAll() {
        if (!taskEnabled) {
            uipLog.info("queryAllData", "定时任务已禁用", "跳过本次执行");
            return I8ResultUtil.success("定时任务已禁用");
        }

        List<GlnccHzcx> glnccHzcxList = glnccHzcxMapper.selectAll();
        int total = glnccHzcxList.size();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        // 限制最大并发数，比如最多10个线程
        int maxThreads = Math.min(10, total);
        ExecutorService executor = Executors.newFixedThreadPool(maxThreads);
        CountDownLatch latch = new CountDownLatch(total);

        for (GlnccHzcx e : glnccHzcxList) {
            executor.submit(() -> {
                try {
                    String nccpkorg = e.getPk_org();
                    String nccbillno = e.getBillno();
                    String dataUrl = e.getCx();
                    String tablename = e.getBdm();

                    if (nccpkorg == null || nccbillno == null || dataUrl == null || tablename == null) {
                        failCount.incrementAndGet();
                        uipLog.warn("queryAllData", "存在字段为空", "单据主键: " + e.getPhid() + "，pk_org:" + nccpkorg + ",ncc单据号:" + nccbillno + ",查询url:" + dataUrl + ",表名:" + tablename);
                        return;
                    }

                    Map<String, Object> mainFieldValue = new HashMap<>();
                    mainFieldValue.put("pk_org", nccpkorg);
                    mainFieldValue.put("billno", nccbillno);
//                    mainFieldValue.put("billdate", "2025-01-01,2025-12-10");
//                    mainFieldValue.put("yearmonth", "2025-01-01,2025-12-10");
                    String queryParams = JSONObject.toJSONString(mainFieldValue);
                    String rtnMsg = nccUtils.PostMethod(dataUrl, queryParams);
                    if (!JSONObject.isValid(rtnMsg)) {
                        failCount.incrementAndGet();
                        uipLog.warn("queryAllData", "无效返回", "单据号：" + nccbillno + ",返回：" + rtnMsg + ",查询参数：" + queryParams);
                        return;
                    }

                    JSONObject jsonRtnMsg = JSONObject.parseObject(rtnMsg);
                    if (!jsonRtnMsg.getBooleanValue("success")) {
                        failCount.incrementAndGet();
                        uipLog.warn("queryAllData", "查询失败", "单据号：" + nccbillno + ",返回：" + rtnMsg + ",查询参数：" + queryParams);
                        return;
                    }

                    JSONArray dataArray = jsonRtnMsg.getJSONArray("data");
                    if (dataArray == null || dataArray.isEmpty()) {
                        failCount.incrementAndGet();
                        if (tablename.startsWith("p_form")) {
                            pFormUipConfigMapper.updatePFormPushDataByPhid(tablename, e.getPhid());
                            uipLog.warn("queryAllData", "data为空", "表单：" + tablename );
                        } else {
                            pFormUipConfigMapper.updateSystemPushDataByPhid(tablename, e.getPhid());
                            uipLog.warn("queryAllData", "data为空", "表单：" + tablename);
                        }
                        //uipLog.warn("queryAllData", "data为空", "单据号：" + nccbillno + ",返回：" + rtnMsg + ",查询参数：" + queryParams);
                        return;
                    }

                    JSONObject datajson = dataArray.getJSONObject(0);
                    String billstatus = datajson.getString("billstatus");
                    String approvestatus = datajson.getString("approvestatus");
                    String settleflag = datajson.getString("settleflag");

                    if (tablename.startsWith("p_form")) {
                        pFormUipConfigMapper.updatePFormQueryDataByBillno(tablename, nccbillno, billstatus, approvestatus, settleflag);
                        //uipLog.info("queryAllData", "测试", nccbillno + "，修改");
                    } else {
                        pFormUipConfigMapper.updateSystemQueryDataByBillno(tablename, nccbillno, billstatus, approvestatus, settleflag);
                        //uipLog.info("queryAllData", "测试", nccbillno + "，修改");
                    }

                    successCount.incrementAndGet();
                } catch (Exception ex) {
                    failCount.incrementAndGet();
                    uipLog.error("queryAllData", "异常处理单据", "单据主键: " + e.getPhid() + "，异常：" + ex.getMessage());
                } finally {
                    latch.countDown(); // 完成后释放一个
                }
            });
        }

        try {
            latch.await(); // 等待所有线程执行完
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            uipLog.error("queryAllData", "线程等待被中断", e.getMessage());
        } finally {
            executor.shutdown(); // 释放线程池资源
        }

        uipLog.info("queryAllData", "定时任务完成", "成功：" + successCount + " 条，失败：" + failCount + " 条");
        return I8ResultUtil.success("执行完成，共：" + total + " 条，成功：" + successCount.get() + " 条，失败：" + failCount.get() + " 条。");
    }

}
