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
            double ss = 100.000000;
            String d = String.format("%.2f",ss);


            String xmlValue = "------=_Part_0_1543245317.1692171700776  Content-Type: application/xop+xml; charset=UTF-8; type=\"text/xml\"  Content-Transfer-Encoding: 8bit  Content-ID: <soap.xml@xfire.codehaus.org>    <soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"><soap:Body><ns1:outSystemWSResponse xmlns:ns1=\"http://outsystem.ats.com.cn\"><ns1:out>&lt;?xml version=\"1.0\" encoding = \"UTF-8\"?>&lt;MBS>   &lt;pub>     &lt;SRCOUTSYSTEMCODE>XZD&lt;/SRCOUTSYSTEMCODE>     &lt;SRCBATCHNO>1692171692651&lt;/SRCBATCHNO>     &lt;TRANSCODE>BASQ02&lt;/TRANSCODE>     &lt;TRANSDATETIME>2023-08-16 15:41:40&lt;/TRANSDATETIME>     &lt;RESPCODE>ER2003&lt;/RESPCODE>     &lt;RESPMSG>报文数据检查时异常：收款明细金额格式不正确！&lt;/RESPMSG>   &lt;/pub>   &lt;resp>     &lt;list/>   &lt;/resp> &lt;/MBS></ns1:out></ns1:outSystemWSResponse></soap:Body></soap:Envelope>  ------=_Part_0_1543245317.1692171700776-- ";
            if (org.apache.commons.lang3.StringUtils.isNotBlank(xmlValue)) {
                xmlValue = xmlValue.substring(xmlValue.indexOf("<ns1:out>")+9,xmlValue.indexOf("</ns1:out>"));
                xmlValue = xmlValue.replaceAll("&lt;","<");
                SAXReader reader = new SAXReader();
                Document document = reader.read(new ByteArrayInputStream(xmlValue.getBytes("UTF-8")));
                Node bodyNode = document.selectSingleNode("//MBS//pub//RESPCODE");
                if (bodyNode != null) {
                    if("ER2003".equals(bodyNode.getText())){
                        Node RESPMSG = document.selectSingleNode("//MBS//pub//RESPMSG");
                        String resMsg = RESPMSG.getText();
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
