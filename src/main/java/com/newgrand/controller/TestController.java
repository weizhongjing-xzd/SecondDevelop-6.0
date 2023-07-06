package com.newgrand.controller;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.ChangeChinesePinyin;
import com.newgrand.utils.i8util.EASTokenHelper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

/**
 * @Author: zhanglixin
 * @Data: 2022/11/16 12:45
 * @Description: TODO
 */
@Slf4j
@Api(tags = "测试用")
@RestController
@RequestMapping("/test")
public class TestController {
    @Autowired
    private UIPCommonMapper uipCommonMapper;


    @Autowired
    private UipLog uipLog;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EASTokenHelper easTokenHelper;


    @RequestMapping(value = "/getdatatest", method = RequestMethod.GET)
    public @ResponseBody
    Object GetDataTest() throws Exception {
        try{
            JSONObject jo = new JSONObject();
            jo.put("data",easTokenHelper.GetToken());

            return jo;
        }catch (Exception ex){
            return ex.getMessage();
        }
    }

    @RequestMapping(value = "/getHRtest", method = RequestMethod.GET)
    public @ResponseBody
    Object GetHRTest() throws Exception {
        try{
            List<Map<String, Object>> dataMap =uipCommonMapper.dynamicSql("select * from qkhr_empview");
            return dataMap;
        }catch (Exception ex){
            return ex.getMessage();
        }
    }

    @RequestMapping(value = "/getHRtest2", method = RequestMethod.GET)
    public @ResponseBody
    Object GetHRTest2() throws Exception {
        try{
            List<Map<String, Object>> dataMap =uipCommonMapper.dynamicSql("select * from TUE01_QYWX");
            return dataMap;
        }catch (Exception ex){
            return ex.getMessage();
        }
    }
    /**
     * 查询i8的组织架构数据
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/getOrgDept", method = RequestMethod.GET)
    public @ResponseBody
    Object GetOrgDept() throws Exception {
        try{
            Date nowTime = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String now = sdf.format(nowTime);
            String querySql = "select * from fg_orglist ";
            List<Map<String, Object>> dataMap = uipCommonMapper.dynamicSql(querySql);
            return dataMap;
        }catch (Exception ex){
        }
        return null;
    }
}
