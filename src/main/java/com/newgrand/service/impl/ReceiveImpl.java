package com.newgrand.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newgrand.domain.model.*;
import com.newgrand.service.ReceiveService;
import com.newgrand.utils.EtonUtil;
import com.newgrand.utils.i8util.I8ResultUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReceiveImpl implements ReceiveService {

    private final JdbcTemplate jdbcTemplate;
    private final EtonUtil etonUtil;
    private static final int BATCH_SIZE = 10000;

    @Value("${esb.url}")
    private String esbUrl;

    @Override
    public void getCustomer() {
        log.info("开始定时同步客户信息任务");
        getESBEnts("customer",esbUrl+"/kapi/v2/cico/basedata/bd_customer/query_all",1);
    }

    @Override
    public void getSupply() {
        log.info("开始定时同步供应商信息任务");
        getESBEnts("supply",esbUrl+"/kapi/v2/cico/basedata/bd_supplier/query_all",1);
    }


    public void getESBEnts(String type,String url, int pageNo){
        log.info("请求地址:{}",url);
        String accessToken = etonUtil.getAppToken();
        // 构建查询参数
        HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();
        urlBuilder.addQueryParameter("pageNo", String.valueOf(pageNo));
        urlBuilder.addQueryParameter("pageSize", "2000");

        String sendUrl = urlBuilder.build().toString();
        OkHttpClient client = new OkHttpClient().newBuilder()
                .connectTimeout(30, TimeUnit.SECONDS) // 连接超时时间
                .readTimeout(60, TimeUnit.SECONDS)    // 读取超时时间
                .writeTimeout(60, TimeUnit.SECONDS)   // 写入超时时间
                .build();
        Request request = new Request.Builder()
                .url(sendUrl)
                .addHeader("Content-Type", "application/json")
                .addHeader("accessToken", accessToken)
                .build();
        try {
            Response response = client.newCall(request).execute();
            String rawResponse = response.body().string();
            JSONObject ret = JSON.parseObject(rawResponse);
            ObjectMapper objectMapper = new ObjectMapper();
            if(!ret.getBooleanValue("status")){
                throw new RuntimeException("请求失败："+rawResponse);
            }
            String data = ret.getString("data");
            if(type.equals("supply")){
                ESBSupplyRetModel ebsRet = objectMapper.readValue(data, ESBSupplyRetModel.class);
                log.info("第{}页数据：{}",pageNo,ebsRet.getPageSize());
                log.info("供应商全部数据共：{}",ebsRet.getTotalCount());
                if(ebsRet.getRows().size()>0){
                    batchInsertSupply(ebsRet.getRows());
                    if(!ebsRet.getLastPage()){
                        pageNo++;
                        getESBEnts(type,url,pageNo);
                    }
                }
            }else{
                ESBCustomerRetModel ebsRet = objectMapper.readValue(data, ESBCustomerRetModel.class);
                log.info("第{}页数据：{}",pageNo,ebsRet.getPageSize());
                log.info("客户全部数据共：{}",ebsRet.getTotalCount());
                if(ebsRet.getRows().size()>0){
                    batchInsertCustomer(ebsRet.getRows());
                    if(!ebsRet.getLastPage()){
                        pageNo++;
                        getESBEnts(type,url,pageNo);
                    }
                }
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
    @Transactional
    @Async
    public void batchInsertSupply(List<EtonSupply> supplys) {
        String table = "eton_supply";
        int batchSize = 2000; // 根据数据库配置调整

        // 去重处理
        Map<String, EtonSupply> uniqueSupplys = supplys.stream()
                .collect(Collectors.toMap(
                        EtonSupply::getNumber,
                        c -> c,
                        (existing, replacement) -> replacement
                ));

        List<EtonSupply> uniqueList = new ArrayList<>(uniqueSupplys.values());

        // 分批处理
        for (int i = 0; i < uniqueList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, uniqueList.size());
            List<EtonSupply> batch = uniqueList.subList(i, end);

            StringBuilder sql = new StringBuilder();
            sql.append("INSERT INTO ").append(table)
                    .append(" (number, name, createorg_name, group_number, group_name) VALUES ");

            List<Object> params = new ArrayList<>();

            for (int j = 0; j < batch.size(); j++) {
                EtonSupply c = batch.get(j);
                if (j > 0) {
                    sql.append(", ");
                }
                sql.append("(?, ?, ?, ?, ?)");
                params.add(c.getNumber());
                params.add(c.getName());
                params.add(c.getCreateorg_name());
                params.add(c.getGroup_number());
                params.add(c.getGroup_name());
            }

            sql.append(" ON DUPLICATE KEY UPDATE ")
                    .append("name = VALUES(name), ")
                    .append("createorg_name = VALUES(createorg_name), ")
                    .append("group_number = VALUES(group_number), ")
                    .append("group_name = VALUES(group_name)");

            jdbcTemplate.update(sql.toString(), params.toArray());
        }
    }


    @Transactional
    public void batchInsertCustomer(List<EtonCustomer> customers) {
        String table = "eton_customer";
        int batchSize = 2000; // 根据数据库配置调整
        log.info("开始插入客户");
        // 去重处理
        Map<String, EtonCustomer> uniqueCustomers = customers.stream()
                .collect(Collectors.toMap(
                        EtonCustomer::getNumber,
                        c -> c,
                        (existing, replacement) -> replacement
                ));

        List<EtonCustomer> uniqueList = new ArrayList<>(uniqueCustomers.values());
        log.info("开始插入客户0");
        // 分批处理
        for (int i = 0; i < uniqueList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, uniqueList.size());
            List<EtonCustomer> batch = uniqueList.subList(i, end);

            StringBuilder sql = new StringBuilder();
            sql.append("INSERT INTO ").append(table)
                    .append(" (id,number,name,createorg_name,group_number,group_name,status,enable,societycreditcode) VALUES ");

            List<Object> params = new ArrayList<>();

            for (int j = 0; j < batch.size(); j++) {
                EtonCustomer c = batch.get(j);
                if (j > 0) {
                    sql.append(", ");
                }
                sql.append("(?, ?, ?, ?, ?, ?, ?, ?, ?)");
                params.add(c.getId());
                params.add(c.getNumber());
                params.add(c.getName());
                params.add(c.getCreateorg_name());
                params.add(c.getGroup_number());
                params.add(c.getGroup_name());
                params.add(c.getStatus());
                params.add(c.getEnable());
                params.add(c.getSocietycreditcode());
            }

            sql.append(" ON DUPLICATE KEY UPDATE ")
                    .append("id = VALUES(id), ")
                    .append("number = VALUES(number), ")
                    .append("name = VALUES(name), ")
                    .append("createorg_name = VALUES(createorg_name), ")
                    .append("group_number = VALUES(group_number), ")
                    .append("group_name = VALUES(group_name),")
                    .append("status = VALUES(status),")
                    .append("enable = VALUES(enable),")
                    .append("societycreditcode = VALUES(societycreditcode)");
            log.info("开始插入客户11");
            jdbcTemplate.update(sql.toString(), params.toArray());
        }
    }


}
