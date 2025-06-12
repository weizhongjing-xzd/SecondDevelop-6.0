package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.mapper.EnterprisePhidMapper;
import com.newgrand.mapper.PFormUipConfigMapper;
import com.newgrand.model.*;
import com.newgrand.service.HandleCustomerService;
import com.newgrand.utils.i8util.HttpStatus;
import com.newgrand.utils.i8util.HttpsHelper;
import com.newgrand.utils.i8util.I8Result;
import com.newgrand.utils.i8util.I8ResultUtil;
import com.newgrand.utils.ncc.Base64Utils;
import com.newgrand.utils.ncc.DataCovertUtils;
import com.newgrand.utils.ncc.RSAUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
public class HandleCustomerServiceImpl implements HandleCustomerService {
    @Autowired
    private UipLog uipLog;
    @Autowired
    private PFormUipConfigMapper pFormUipConfigMapper;
    @Autowired
    private EnterprisePhidMapper enterprisePhidMapper;

    //RSA 获取公钥的key
    public static final String RSA_PUBLIC_KEY = "RSA_XZJTGK_PublicKey_Customer_Query";
    //RSA 获取私钥的key
    public static final String RSA_PRIVATE_KEY = "RSA_XZJTGK_PrivateKey_Customer_Query";
    // 加密算法RSA
    public static final String KEY_ALGORITHM = "RSA";
    //初始化密钥大小
    public static final Integer INITIALIZE = 1024;
    //RSA最大加密明文大小
    public static final Integer MAX_ENCRYPT_BLOCK = 117;
    //RSA最大解密密文大小
    public static final Integer MAX_DECRYPT_BLOCK = 128;
    //签名算法
    public static final String SIGNATURE_ALGORITHM = "SHA1withRSA";

    //徐州sha1私钥代码
    @Value("${inner.jtkg.sha1withrsa.privatekey}")
    private String privatekey;

    //private String privatekey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAK3C4Klrc8mUDtpGyN9FQU4wOUoGhmdRrSKoAiXgjVGwvEzQ/sizzKN23pMFs5R+pH8h95d3IuFCr9l7qU2ISDgqRcrCMMWIJa7iIo8nK75fRLaXw+I3vRbpTSeTcpEIeYbqGcVhjxjS4uTCbBh7H5TJ4CTQDJv81VSIjx5fAQs7AgMBAAECgYAF7ln2znkkT052euYOYPHKtnCuKyzZR/tt7GguXMzWFf9Ha/bWaPS6O6t7Pz2S+wOoZ0NpQyLIp5sTBFqSD+3PFn/+tE6y07bS3MZY4aTvvxiaCmmswFEogL24zwCLd1rEj/uK9h+s7M9jez4J1bBUDukacEKHjRx8ccZBnmE0oQJBAOpBiWYIHKkeLmBmF0UgkfJGATJgJryKsSIVlnxL/0HBBg/kmaJfUvV3HMgnfh7GiMwgJYRu4WxmxHMFPf7SjMsCQQC949h/0VPLuqW+0pgn30x3BpbW1Md/jlAL2s7rR7QBSWSABIptD5wnUA22kza3MZgm0KpXEE3GGXiYJc/S3p1RAkAR7eIuRQCskPrLtgSh7dQ9zs3YpTNRyuuzyCM0cDyhM7zbCowXuWQIFY3GY/9rK5bcyLkWYcYvHc57XzNXhZXxAkAHwmW4Y19fNdNMBuL8zh0byAMl6C/2wGP4+An4h0eNvegDaywU5Mxmtti4my9jMP2cqG4tfJcQ/z10SidB4KLhAkEAmrjfbpW5HtE3HRLd1SRU1vDwwgOTkdH0N8OaBFXdJ98yiRZUAeRh1+4aNqlSXtW5oYfnC7oUEiWIIJWGSQuTpw==";

    //客商新增接口
    @Value("${request.url.customerUpload}")
    private String customerUploadUrl;
    //客商查询接口
    @Value("${request.url.customerQuery}")
    private String customerQueryUrl;
    //客商银行新增接口
    @Value("${request.url.customerBankUpload}")
    private String customerBankUploadUrl;

    @Value("${inner.jtkg.sha1withrsa.merchantNo}")
    private String merchantNo;

    @Value("${my.task.pushCron}")
    private String pushCron;
    // 读取配置开关（默认false）
    @Value("${my.task.enabled:false}")
    private boolean taskEnabled;

    @Override
    public I8ReturnModel push(String phid) throws Exception {
        //查询数据
        String mainQuery = "select * from jkncc_ksts";
/*

        QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper = new QueryWrapper<>();
        pFormUipConfigQueryWrapper.eq("u_uid", jkdm);
        List<PFormUipConfig> pFormUIPConfigs = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper);
        if (pFormUIPConfigs == null || pFormUIPConfigs.size() == 0) {
            return I8ResultUtil.error("未查询到:" + jkdm + ",相关取数配置信息.");
        }
        PFormUipConfig pFormUIPConfig = pFormUIPConfigs.get(0);
        String mainQuery = pFormUIPConfig.getUMainsql();
*/
        List<Map<String, Object>> queryMainList = pFormUipConfigMapper.getQueryDataNoXh(mainQuery, phid);

        // 数据转换
        List<CustomerEnterpriseReq> customerList = queryMainList.stream()
                .map(this::convertToCustomerEnterprise)
                .collect(Collectors.toList());

        ResultReq req = new ResultReq();
        req.setSendOrgDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        req.setCustomerEnterpriseReqList(customerList);
        // 数据拼接
        ResultReq commonData = signMsg(req);
        uipLog.info("pushCustomer", "客商推送", "推送数据:" + JSONObject.toJSONString(commonData));
        // 推送数据
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Content-type", "application/json; charset=UTF-8")
        };
        StringEntity customerPushData = new StringEntity(JSONObject.toJSONString(commonData), "UTF-8");
        String responseResult = HttpsHelper.Post(customerUploadUrl, customerPushData, headers);
        // 强制将 UTF-8 编码的字符串（被错误处理为 Latin1）纠正回来
        String fixedResponseResult = new String(responseResult.getBytes("ISO-8859-1"), "UTF-8");
        uipLog.info("pushCustomer", "客商推送", "推送返回:" + fixedResponseResult);
        // 返回信息处理
        JSONObject json = JSONObject.parseObject(fixedResponseResult);
        if (json.get("code") != null && HttpStatus.SUCCESS.equals(json.getString("code"))) {
            uipLog.info("pushCustomer", "客商推送", "推送成功。");

            String desc = json.getString("desc");
            //pFormUipConfigMapper.updateCustomerPushDataByPhid("1", phid);

            ExecutorService executor = Executors.newCachedThreadPool();
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(1000);
                        pFormUipConfigMapper.updateCustomerPushDataByPhid("1", phid);
                    } catch (Exception e) {
                        uipLog.info("pushCustomer", "更新同步标记异常:", e.getMessage());
                    }
                }
            });
            return I8ResultUtil.success("推送成功");
        } else {
            String errorMsg = json.getString("desc");
            return I8ResultUtil.error("推送返回错误：" + errorMsg);
        }

    }

    @Scheduled(cron = "${my.task.pushCron}")
    @Override
    public I8ReturnModel pushAll() throws Exception {
        if (!taskEnabled) {
            uipLog.info("pushCustomerAllData", "定时任务已禁用", "跳过本次执行");
            return I8ResultUtil.success("定时任务已禁用");
        }

        List<String> phidList = enterprisePhidMapper.selectPhids();
        int successCount = 0;
        int failCount = 0;

        //uipLog.info("pushCustomerAllData", "开始推送客商信息，Phid 共计条数: " + phidList.size(), phidList.toString());

        for (String phid : phidList) {
            try {
                this.push(phid);
                successCount++;
                //uipLog.info("pushAllData", "成功推送 phid: " + phid, "");
            } catch (Exception e) {
                failCount++;
                uipLog.error("pushCustomerAllData", "推送失败 phid: " + phid, e.getMessage());
            }
        }

        String resultMsg = String.format("推送客商信息完成，总数: %d，成功: %d，失败: %d",
                phidList.size(), successCount, failCount);

        return I8ResultUtil.success(resultMsg);
    }
/*
    @Override
    public I8ReturnModel push(String phid) throws Exception {
        //查询数据
        String mainQuery = "select * from jkncc_ksts";

        QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper = new QueryWrapper<>();
        pFormUipConfigQueryWrapper.eq("u_uid", jkdm);
        List<PFormUipConfig> pFormUIPConfigs = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper);
        if (pFormUIPConfigs == null || pFormUIPConfigs.size() == 0) {
            return I8ResultUtil.error("未查询到:" + jkdm + ",相关取数配置信息.");
        }
        PFormUipConfig pFormUIPConfig = pFormUIPConfigs.get(0);
        String mainQuery = pFormUIPConfig.getUMainsql();

        List<Map<String, Object>> queryMainList = pFormUipConfigMapper.getQueryDataNoXh(mainQuery, phid);

        // 推送前先查询数据
        QueryReq queryreq = new QueryReq();
        queryreq.setStartDate("2001-01-01");
        //queryreq.setEndDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        queryreq.setMerchantNo(merchantNo); //商户号
        queryreq.setKeyWords((String) queryMainList.get(0).get("creditCode"));
        // 查询数据
        QueryReq queryCommonData = outSignMsg(queryreq);
        uipLog.info("queryCustomer", "供应商查询", "查询参数: " + JSONObject.toJSONString(queryCommonData));
        // 查询数据
        Header[] queryHeaders = new BasicHeader[]{
                new BasicHeader("Content-type", "application/json; charset=UTF-8")
        };
        StringEntity customerQueryData = new StringEntity(JSONObject.toJSONString(queryCommonData), "UTF-8");
        String queryResponse = HttpsHelper.Post(customerQueryUrl, customerQueryData, queryHeaders);
        String fixedQueryResponse = new String(queryResponse.getBytes("ISO-8859-1"), "UTF-8");
        uipLog.info("queryCustomer", "供应商查询", "查询返回:" + fixedQueryResponse);
        JSONObject queryJson = JSONObject.parseObject(fixedQueryResponse);
        JSONArray dataArray = queryJson.getJSONArray("data");

        //查询数据为空
        if(dataArray.isEmpty()){
            // 数据转换
            List<CustomerEnterpriseReq> customerList = queryMainList.stream()
                    .map(this::convertToCustomerEnterprise)
                    .collect(Collectors.toList());

            ResultReq req = new ResultReq();
            req.setSendOrgDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            req.setCustomerEnterpriseReqList(customerList);
            // 数据拼接
            ResultReq commonData = signMsg(req);
            uipLog.info("pushCustomer", "供应商推送", "推送数据:" + JSONObject.toJSONString(commonData));
            // 推送数据
            Header[] headers = new BasicHeader[]{
                    new BasicHeader("Content-type", "application/json; charset=UTF-8")
            };
            StringEntity customerPushData = new StringEntity(JSONObject.toJSONString(commonData), "UTF-8");
            String responseResult = HttpsHelper.Post(customerUploadUrl, customerPushData, headers);
            // 强制将 UTF-8 编码的字符串（被错误处理为 Latin1）纠正回来
            String fixedResponseResult = new String(responseResult.getBytes("ISO-8859-1"), "UTF-8");
            uipLog.info("pushCustomer", "供应商推送", "推送返回:" + fixedResponseResult);
            // 返回信息处理
            JSONObject json = JSONObject.parseObject(fixedResponseResult);
            if (json.get("code") != null && HttpStatus.SUCCESS.equals(json.getString("code"))) {
                uipLog.info("pushCustomer", "供应商推送", "推送成功");
                return I8ResultUtil.success("推送成功");
            } else {
                String errorMsg = json.getString("desc");
                return I8ResultUtil.error("推送返回错误：" + errorMsg);
            }
        }else{

            return I8ResultUtil.error("已经存在重复数据");
        }

    }
*/

    @Override
    public I8ReturnModel query(String phid) throws Exception {
        String mainQuery = "select * from jkncc_ksts";
/*

        QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper = new QueryWrapper<>();
        pFormUipConfigQueryWrapper.eq("u_uid", jkdm);
        List<PFormUipConfig> pFormUIPConfigs = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper);
        if (pFormUIPConfigs == null || pFormUIPConfigs.size() == 0) {
            return I8ResultUtil.error("未查询到:" + jkdm + ",相关取数配置信息.");
        }
        PFormUipConfig pFormUIPConfig = pFormUIPConfigs.get(0);
        String mainQuery = pFormUIPConfig.getUMainsql();
*/
        List<Map<String, Object>> queryMainList = pFormUipConfigMapper.getQueryDataNoXh(mainQuery, phid);

        QueryReq req = new QueryReq();
        req.setStartDate("2001-01-01");
        req.setEndDate(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        req.setMerchantNo(merchantNo); // 商户号
        req.setKeyWords((String) queryMainList.get(0).get("creditCode"));
        //查询数据
        QueryReq commonData = outSignMsg(req);
        uipLog.info("queryCustomer", "供应商查询", "查询参数: " + JSONObject.toJSONString(commonData));
        //查询数据
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Content-type", "application/json; charset=UTF-8")
        };
        StringEntity customerQueryData = new StringEntity(JSONObject.toJSONString(commonData), "UTF-8");
        String queryResult = HttpsHelper.Post(customerQueryUrl, customerQueryData, headers);
        String fixedQueryResult = new String(queryResult.getBytes("ISO-8859-1"), "UTF-8");
        uipLog.info("queryCustomer", "供应商查询", "查询返回:" + fixedQueryResult);

        JSONObject json = JSONObject.parseObject(fixedQueryResult);
        if (json.get("code") != null && HttpStatus.SUCCESS.equals(json.getString("code"))) {

            JSONArray dataArray = json.getJSONArray("data");
            String dataJson = JSONObject.toJSONString(dataArray);
            uipLog.info("queryCustomer", "供应商查询", "data内容为: " + dataJson);
            return I8ResultUtil.success("查询成功");
        } else {
            String errorMsg = json.getString("desc");
            return I8ResultUtil.error("查询返回错误：" + errorMsg);
        }
    }

    @Override
    public I8ReturnModel pushBank(String phid) throws Exception {

        String mainQuery = "select * from jkncc_ksts_d";
/*

        QueryWrapper<PFormUipConfig> pFormUipConfigQueryWrapper = new QueryWrapper<>();
        pFormUipConfigQueryWrapper.eq("u_uid", jkdm);
        List<PFormUipConfig> pFormUIPConfigs = pFormUipConfigMapper.selectList(pFormUipConfigQueryWrapper);
        if (pFormUIPConfigs == null || pFormUIPConfigs.size() == 0) {
            return I8ResultUtil.error("未查询到:" + jkdm + ",相关取数配置信息.");
        }
        PFormUipConfig pFormUIPConfig = pFormUIPConfigs.get(0);
        String mainQuery = pFormUIPConfig.getUMainsql();
*/
        List<Map<String, Object>> queryMainList = pFormUipConfigMapper.getQueryDataNoXh(mainQuery, phid);
        List<CustomerEnterpriseBankReq> customerList = HandleCustomerServiceImpl.convertToCustomerEnterpriseBankReqList(queryMainList);

        ResultBankReq req = new ResultBankReq();
        req.setCustomerEnterpriseBankReqList(customerList);
        // 拼接推送客商银行数据
        ResultBankReq commonData = signBankMsg(req);
        uipLog.info("pushCustomer", "客商银行推送", "推送数据:" + JSONObject.toJSONString(commonData));
        // 推送推送客商银行数据
        Header[] headers = new BasicHeader[]{
                new BasicHeader("Content-type", "application/json; charset=UTF-8")
        };
        StringEntity customerPushBankData = new StringEntity(JSONObject.toJSONString(commonData), "UTF-8");
        String pushBankResult = HttpsHelper.Post(customerBankUploadUrl, customerPushBankData, headers);
        String fixedPushBankResult = new String(pushBankResult.getBytes("ISO-8859-1"), "UTF-8");
        uipLog.info("pushCustomer", "客商银行推送", "推送返回信息:" + fixedPushBankResult);
        // 推送返回信息处理
        JSONObject json = JSONObject.parseObject(fixedPushBankResult);
        if (json.get("code") != null && HttpStatus.SUCCESS.equals(json.getString("code"))) {
            uipLog.info("pushCustomer", "客商银行推送", "推送成功。");
            return I8ResultUtil.success(json.getString("desc"), json.getJSONArray("data"));
        } else {
            String errorMsg = json.getString("desc");
            return I8ResultUtil.error("查询返回错误：" + errorMsg);
        }
    }

    @Scheduled(cron = "${my.task.pushCron}")
    @Override
    public I8ReturnModel pushBankAll() throws Exception {
        if (!taskEnabled) {
            uipLog.info("pushCustomerBankAllData", "定时任务已禁用", "跳过本次执行");
            return I8ResultUtil.success("定时任务已禁用");
        }

        List<String> phidList = enterprisePhidMapper.selectPhids();
        int successCount = 0;
        int failCount = 0;

        //uipLog.info("pushCustomerBankAllData", "开始推送客商银行信息，共计 PHID 条数: " + phidList.size(), phidList.toString());

        for (String phid : phidList) {
            try {
                this.pushBank(phid);
                successCount++;
                //uipLog.info("pushAllData", "成功推送 phid: " + phid, "");
            } catch (Exception e) {
                failCount++;
                uipLog.error("pushCustomerBankAllData", "推送失败 phid: " + phid, e.getMessage());
            }
        }

        String resultMsg = String.format("推送客商银行信息完成，总数: %d，成功: %d，失败: %d",
                phidList.size(), successCount, failCount);

        return I8ResultUtil.success(resultMsg);
    }

    //查询客商信息拼接请求参数
    private QueryReq outSignMsg(QueryReq req) throws Exception {
        Date now = new Date();
        QueryReq commonData = new QueryReq();
        commonData.setSendOrgDate(req.getSendOrgDate());
        commonData.setMerchantNo(req.getMerchantNo());
        commonData.setStartDate(req.getStartDate());
        commonData.setEndDate(req.getEndDate());
        commonData.setKeyWords(req.getKeyWords());
        commonData.setSource(req.getSource());
        //签名
        String signMsg = "";
        //拼接请求参数串
        TreeMap<String, Object> map = new TreeMap();
        map.put("merchantNo", req.getMerchantNo());
        map.put("sendOrgDate", req.getSendOrgDate());
        map.put("startDate", req.getStartDate());
        map.put("endDate", req.getEndDate());
        map.put("keyWords", req.getKeyWords());
        map.put("source", req.getSource());
        String result = DataCovertUtils.treeMapJoin(map);
        signMsg = RSAUtils.sign(result.getBytes(), privatekey);
        commonData.setSignMsg(signMsg);
        return commonData;
    }

    //推送客商信息拼接请求参数
    private ResultReq signMsg(ResultReq req) throws Exception {
        //组装数据
        List<CustomerEnterpriseReq> customerEnterpriseReqList = req.getCustomerEnterpriseReqList();
        if (CollectionUtils.isEmpty(customerEnterpriseReqList)) {
            throw new RuntimeException("请传入数据");
        }
        //公共参数
        ResultReq commonData = new ResultReq();
        commonData.setSendOrgDate(req.getSendOrgDate());
        commonData.setTotalCount(customerEnterpriseReqList.size());
        //当前服务器时间
        Date now = new Date();
        for (CustomerEnterpriseReq companyInfo : customerEnterpriseReqList) {
            companyInfo.setCreateTime(now);
            if (StringUtils.isEmpty(companyInfo.getBelongOrg())) {
                companyInfo.setBelongOrg("徐州市交通控股集团有限公司");
            }
        }
        commonData.setCustomerEnterpriseReqList(customerEnterpriseReqList);
        //签名
        String signMsg = "";
        //拼接请求参数串
        TreeMap<String, Object> map = new TreeMap();
        map.put("sendOrgDate", req.getSendOrgDate());
        map.put("totalCount", customerEnterpriseReqList.size());

        //集合
        List<Map<String, Object>> subMapList = Lists.newArrayList();
        for (CustomerEnterpriseReq customerEnterpriseInfo : customerEnterpriseReqList) {
            Map subMap = new TreeMap<String, Object>();
            // subMap.put("code", customerEnterpriseInfo.getType() + customerEnterpriseInfo.getSource() + flowDate + randomNumber);
            subMap.put("name", customerEnterpriseInfo.getName());
            subMap.put("creditCode", customerEnterpriseInfo.getCreditCode());
            subMap.put("type", customerEnterpriseInfo.getType());
            subMap.put("represent", customerEnterpriseInfo.getRepresent());
            subMap.put("country", customerEnterpriseInfo.getCountry());
            subMap.put("province", customerEnterpriseInfo.getProvince());
            subMap.put("city", customerEnterpriseInfo.getCity());
            subMap.put("detail", customerEnterpriseInfo.getDetail());
            subMap.put("linkMan", customerEnterpriseInfo.getLinkMan());
            subMap.put("linkPhone", customerEnterpriseInfo.getLinkPhone());
            subMap.put("linkAddress", customerEnterpriseInfo.getLinkAddress());
            subMap.put("taxpayerName", customerEnterpriseInfo.getTaxpayerName());
//            subMap.put("bankCategory", customerEnterpriseInfo.getBankCategory());
//            subMap.put("bankDeposit", customerEnterpriseInfo.getBankDeposit());
//            subMap.put("bankCode", customerEnterpriseInfo.getBankCode());
//            subMap.put("bankManName", customerEnterpriseInfo.getBankManName());
//            subMap.put("interbankNo", customerEnterpriseInfo.getInterbankNo());
//            subMap.put("bankProvince", customerEnterpriseInfo.getBankProvince());
//            subMap.put("bankRegion", customerEnterpriseInfo.getBankRegion());
            subMap.put("supplierStatus", customerEnterpriseInfo.getSupplierStatus());
            subMap.put("belongOrg", customerEnterpriseInfo.getBelongOrg());
//            subMap.put("accountType", customerEnterpriseInfo.getAccountType());
//            subMap.put("accountStatus", customerEnterpriseInfo.getAccountStatus());
//            subMap.put("accountEnableStatus", customerEnterpriseInfo.getAccountEnableStatus());
            subMap.put("source", customerEnterpriseInfo.getSource());
            subMap.put("attachment", customerEnterpriseInfo.getAttachment());
            subMapList.add(subMap);
        }
        //集合
        map.put("customerEnterpriseReqList", subMapList);
        String result = HandleCustomerServiceImpl.treeMapJoin(map);
        //uipLog.info("pushCustomer", "供应商推送", "推送签名:" + result);
        //uipLog.info("pushCustomer", "供应商推送", "推送私钥:" + privatekey);
        signMsg = RSAUtils.sign(result.getBytes(StandardCharsets.UTF_8), privatekey);
        commonData.setSignMsg(signMsg);
        // commonData.setSignOriginalMsg(result);
        return commonData;
    }


    //推送客商银行信息拼接
    private ResultBankReq signBankMsg(ResultBankReq req) throws Exception {
        //组装数据
        List<CustomerEnterpriseBankReq> customerEnterpriseBankReqList = req.getCustomerEnterpriseBankReqList();
        if (CollectionUtils.isEmpty(customerEnterpriseBankReqList)) {
            throw new RuntimeException("请传入数据");
        }
        //公共参数
        ResultBankReq commonData = new ResultBankReq();
        commonData.setSendOrgDate(req.getSendOrgDate());
        commonData.setTotalCount(customerEnterpriseBankReqList.size());
        //当前服务器时间
        Date now = new Date();
        for (CustomerEnterpriseBankReq companyInfo : customerEnterpriseBankReqList) {
            companyInfo.setCreateTime(now);
        }
        commonData.setCustomerEnterpriseBankReqList(customerEnterpriseBankReqList);
        //签名
        String signMsg = "";
        //拼接请求参数串
        TreeMap<String, Object> map = new TreeMap();
        map.put("sendOrgDate", req.getSendOrgDate());
        map.put("totalCount", customerEnterpriseBankReqList.size());

        //集合
        List<Map<String, Object>> subMapList = org.apache.commons.compress.utils.Lists.newArrayList();
        for (CustomerEnterpriseBankReq customerEnterpriseInfo : customerEnterpriseBankReqList) {
            Map subMap = new TreeMap<String, Object>();
            subMap.put("name", customerEnterpriseInfo.getName());
            subMap.put("creditCode", customerEnterpriseInfo.getCreditCode());
            subMap.put("bankCategory", customerEnterpriseInfo.getBankCategory());
            subMap.put("bankDeposit", customerEnterpriseInfo.getBankDeposit());
            subMap.put("bankCode", customerEnterpriseInfo.getBankCode());
            subMap.put("bankManName", customerEnterpriseInfo.getBankManName());
            subMap.put("interbankNo", customerEnterpriseInfo.getInterbankNo());
            subMap.put("bankProvince", customerEnterpriseInfo.getBankProvince());
            subMap.put("bankRegion", customerEnterpriseInfo.getBankRegion());
            subMap.put("accountType", customerEnterpriseInfo.getAccountType());
            subMap.put("accountStatus", customerEnterpriseInfo.getAccountStatus());
            subMap.put("accountEnableStatus", customerEnterpriseInfo.getAccountEnableStatus());
            subMap.put("source", customerEnterpriseInfo.getSource());
            subMapList.add(subMap);
        }
        //集合
        map.put("customerEnterpriseBankReqList", subMapList);
        String result = HandleCustomerServiceImpl.treeMapJoin(map);

        signMsg = RSAUtils.sign(result.getBytes(StandardCharsets.UTF_8), privatekey);
        commonData.setSignMsg(signMsg);
        // commonData.setSignOriginalMsg(result);
        return commonData;
    }

    public static String treeMapJoin(TreeMap<String, Object> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() instanceof List) {
                sb.append(entry.getKey()).append("=");
                for (Map subMap : (List<TreeMap<String, Object>>) entry.getValue()) {
                    Set<Map.Entry<String, Object>> entrySet = ((TreeMap<String, Object>) subMap).entrySet();
                    for (Map.Entry<String, Object> subEntry : entrySet) {
                        sb.append(subEntry.getValue()).append(",");
                    }
                    //去掉最后,
                    String result = sb.toString();
                    result = result.substring(0, result.length() - 1).concat("|");
                    sb = new StringBuilder(result);
                }
                //去掉最后|
                String result = sb.toString();
                result = result.substring(0, result.length() - 1);
                sb = new StringBuilder(result).append("&");
            } else {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
        }
        if (sb.toString().endsWith("&")) {
            String result = sb.toString();
            result = result.substring(0, result.length() - 1);
            sb = new StringBuilder(result);
        }

        return sb.toString();

    }

    //将List<Map<String,Object>>转换成List<CustomerEnterpriseReq> 转换方法
    private CustomerEnterpriseReq convertToCustomerEnterprise(Map<String, Object> map) {
        CustomerEnterpriseReq req = new CustomerEnterpriseReq();
        req.setName((String) map.get("name"));
        req.setCreditCode((String) map.get("creditCode"));
        req.setType((String) map.get("type"));
        req.setRepresent((String) map.get("represent"));
        req.setCountry((String) map.get("country"));
        req.setProvince((String) map.get("province"));
        req.setCity((String) map.get("city"));
        req.setDetail((String) map.get("detail"));
        req.setLinkMan((String) map.get("linkMan"));
        req.setLinkPhone((String) map.get("linkPhone"));
        req.setLinkAddress((String) map.get("linkAddress"));
//        req.setTaxpayerName((String) map.get("taxpayer_name"));
//        req.setBankCategory((String) map.get("bank_category"));
//        req.setBankDeposit((String) map.get("bank_deposit"));
//        req.setBankCode((String) map.get("bank_code"));
//        req.setBankManName((String) map.get("bank_man_name"));
//        req.setInterbankNo((String) map.get("interbank_no"));
//        req.setBankProvince((String) map.get("bank_province"));
//        req.setBankRegion((String) map.get("bank_region"));
        req.setSupplierStatus((String) map.get("supplierStatus"));
        req.setBelongOrg((String) map.get("belongRrg"));
//        req.setAccountType((String) map.get("account_type"));
//        req.setAccountStatus((String) map.get("account_status"));
//        req.setAccountEnableStatus((String) map.get("account_enable_status"));
        req.setSource((String) map.get("sourc"));
        req.setAttachment((String) map.get("attachment"));
        return req;
    }


    public static List<CustomerEnterpriseBankReq> convertToCustomerEnterpriseBankReqList(List<Map<String, Object>> dataList) {
        List<CustomerEnterpriseBankReq> resultList = new ArrayList<>();

        for (Map<String, Object> map : dataList) {
            CustomerEnterpriseBankReq req = new CustomerEnterpriseBankReq();

            req.setName((String) map.get("compname"));
            req.setCreditCode((String) map.get("creditCode"));
            req.setBankCategory((String) map.get("bankCategory"));
            req.setBankDeposit((String) map.get("bankDeposit"));
            req.setBankCode((String) map.get("bankCode"));
            req.setBankManName((String) map.get("bankManName"));
            req.setInterbankNo((String) map.get("interbankNo"));
            req.setBankProvince((String) map.get("bankProvince"));
            req.setBankRegion((String) map.get("bankRegion"));
            req.setAccountType((String) map.get("accountType"));
            req.setAccountStatus((String) map.get("accountStatus"));
            req.setAccountEnableStatus((String) map.get("accountEnableStatus"));
            req.setSource((String) map.get("sourc"));

            resultList.add(req);
        }

        return resultList;
    }

}
