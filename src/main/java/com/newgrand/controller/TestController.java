package com.newgrand.controller;

import com.alibaba.fastjson.JSONObject;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.i8util.EASTokenHelper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.Node;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import java.io.ByteArrayInputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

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
            String xmlValue = "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">\n" +
                    "   <soap:Body>\n" +
                    "      <ns1:outSystemWSResponse xmlns:ns1=\"http://outsystem.ats.com.cn\">\n" +
                    "         <ns1:out><![CDATA[<?xml version=\"1.0\" encoding = \"UTF-8\"?><MBS>\n" +
                    "  <pub>\n" +
                    "    <RESPCODE>ER1002</RESPCODE>\n" +
                    "    <RESPMSG>对接系统代码非法</RESPMSG>\n" +
                    "    <TENANTID>10001</TENANTID>\n" +
                    "  </pub>\n" +
                    "</MBS>]]></ns1:out>\n" +
                    "      </ns1:outSystemWSResponse>\n" +
                    "   </soap:Body>\n" +
                    "</soap:Envelope>";
            if (org.apache.commons.lang3.StringUtils.isNotBlank(xmlValue)) {
                SAXReader reader = new SAXReader();
                Document document = reader.read(new ByteArrayInputStream(xmlValue.getBytes("UTF-8")));
                Node bodyNode = document.selectSingleNode("//soap:Envelope//soap:Body");
                if (bodyNode != null) {
                    Element elResponse = ((Element) bodyNode).element("outSystemWSResponse");
                    if (elResponse != null) {
                        Element elResult = elResponse.element("out");
                        if (elResult != null) {
                            String resultXml = elResult.getText();
                            if (org.apache.commons.lang3.StringUtils.isNotBlank(resultXml)) {
                                Document documentInner = reader.read(new ByteArrayInputStream(resultXml.getBytes("UTF-8")));
                                Element el = (Element)documentInner.selectSingleNode("//pub//RESPCODE");
                                if("ER1002".equals(el.getText())){
                                    Element resMsgEl = (Element)documentInner.selectSingleNode("//pub//RESPMSG");
                                    String resMsg = resMsgEl.getText();
                                }
                            }
                        }
                    }
                }
            }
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
