package com.newgrand.controller;

import com.alibaba.fastjson.JSONObject;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.i8util.EASTokenHelper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import nccloud.open.api.auto.token.cur.utils.APICurUtils;
import nccloud.open.api.auto.token.itf.IAPIUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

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

    @Value("${ncc.url}")
    private String nccUrl;

    @Value("${ncc.ip}")
    private String nccIp;

    @Value("${ncc.port}")
    private String nccPort;

    @Value("${ncc.biz_center}")
    private String nccBizCenter;

    @Value("${ncc.client_id}")
    private String nccClientId;

    @Value("${ncc.client_secret}")
    private String nccClientSecret;

    @Value("${ncc.pubKey}")
    private String nccPubKey;

    @Value("${ncc.username}")
    private String nccUsername;

    @Value("${ncc.password}")
    private String nccPassword;

    @Value("${i8.database}")
    private String i8Database;

    @RequestMapping(value = "/getdatatest", method = RequestMethod.GET)
    public @ResponseBody
    Object GetDataTest() throws Exception {
        try{
            JSONObject jo = new JSONObject();
            //String rtn = "{\"errCode\":0,\"errMsg\":null,\"errStackTrace\":null,\"data\":\"{\\\"taskId\\\":null,\\\"result\\\":\\\"{\\\\\\\"analysisTime\\\\\\\":173,\\\\\\\"errs\\\\\\\":{2:{\\\\\\\"col\\\\\\\":\\\\\\\"creator\\\\\\\",\\\\\\\"msg\\\\\\\":\\\\\\\"应为制单人，当前为空\\\\\\\",\\\\\\\"type\\\\\\\":\\\\\\\"c\\\\\\\",\\\\\\\"val\\\\\\\":\\\\\\\"\\\\\\\"}},\\\\\\\"prepareTime\\\\\\\":0,\\\\\\\"saveTime\\\\\\\":0,\\\\\\\"sucs\\\\\\\":{},\\\\\\\"totalTime\\\\\\\":173}\\\"}\",\"description\":null,\"description_cn\":null}";
            IAPIUtils util = null;
            util = new APICurUtils();//2021.05版本及以后版本
            util.init(nccIp, nccPort, nccBizCenter, nccClientId, nccClientSecret, nccPubKey, nccUsername, null);//初始化参数
            String token = util.getToken();
            util.setApiUrl("nccloud/api/riaorg/orgmanage/org/queryOrgByCode");
            String result = util.getAPIRetrun(token, "");
            return jo;
        }catch (Exception ex){
            return ex.getMessage();
        }
    }


    @RequestMapping(value = "/getParam", method = RequestMethod.GET)
    public @ResponseBody
    Object getParam() throws Exception {
        try{
            return "当前i8账套:"+i8Database;
        }catch (Exception ex){
        }
        return null;
    }

}
