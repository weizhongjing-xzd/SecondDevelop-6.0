package com.newgrand.service.impl;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.http.webservice.SoapClient;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.Fc3RecTakeMapper;
import com.newgrand.mapper.PFormEasConfigMapper;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.PFormEasConfig;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.I8ResultUtil;
import com.newgrand.utils.i8util.StringHelper;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.dom4j.DocumentHelper;
import org.dom4j.Node;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/12 14:24
 * @Description: TODO
 */
@Service
public class Fc3RecTakeService {

    @Autowired
    private UipLog uipLog;

    @Value("${mbs.url}")
    private String mbsUrl;

    @Autowired
    private PFormEasConfigMapper pFormEasConfigMapper;

    @Autowired
    private Fc3RecTakeMapper fc3RecTakeMapper;

    public I8ReturnModel syncMBS(String phid) {
        try
        {
            uipLog.info("fc3RecTake", "同步保融","phid:"+phid);

            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder;
            builder = documentBuilderFactory.newDocumentBuilder();
            Document document = builder.newDocument();
            Element MBS = document.createElement("MBS");
            Element pub = document.createElement("pub");
            Element SRCOUTSYSTEMCODE = document.createElement("SRCOUTSYSTEMCODE");
            SRCOUTSYSTEMCODE.setTextContent("XZD");
            Element SRCBATCHNO = document.createElement("SRCBATCHNO");
            SRCBATCHNO.setTextContent(String.valueOf(System.currentTimeMillis()));
            Element TRANSCODE = document.createElement("TRANSCODE");
            TRANSCODE.setTextContent("BASQ02");
            Date nowTime = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Element TRANSDATETIME = document.createElement("TRANSDATETIME");
            TRANSDATETIME.setTextContent(sdf.format(nowTime));
            pub.appendChild(SRCOUTSYSTEMCODE);
            pub.appendChild(SRCBATCHNO);
            pub.appendChild(TRANSCODE);
            pub.appendChild(TRANSDATETIME);
            Element req = document.createElement("req");
            Element list = document.createElement("list");
            Element detail = document.createElement("detail");

            QueryWrapper<PFormEasConfig> pFormEasConfigQueryWrapper = new QueryWrapper<>();
            pFormEasConfigQueryWrapper.eq("u_uid", "skrl");
            List<PFormEasConfig> pFormEasConfigList = pFormEasConfigMapper.selectList(pFormEasConfigQueryWrapper);
            if (pFormEasConfigList == null || pFormEasConfigList.size() == 0) {
                return I8ResultUtil.error("未查询到:skrl,相关取数配置信息.");
            }
            PFormEasConfig pFormEasConfig = pFormEasConfigList.get(0);

            String mainQuery = pFormEasConfig.getUMainsql();
            String detailQuery = pFormEasConfig.getUDetailsql();
            String detailQuery2 = pFormEasConfig.getUDetailsql2();
            String easapi = pFormEasConfig.getUEasapi();
            String tabname = pFormEasConfig.getUTabname();


            List<Map<String, Object>> queryMainList = pFormEasConfigMapper.getQueryDataForSql(mainQuery+" and temp.phid='"+phid+"'");
            if (queryMainList == null || queryMainList.size() == 0) {
                return I8ResultUtil.error("主表未查询到数据.");
            }

            Map<String,Object> mainData = queryMainList.get(0);
            Element CLAIURID = document.createElement("CLAIURID");
            CLAIURID.setTextContent(StringHelper.nullToEmpty(mainData.get("claiurid")));
            detail.appendChild(CLAIURID);

            Element BANKACCOUNTNUMBER = document.createElement("BANKACCOUNTNUMBER");
            BANKACCOUNTNUMBER.setTextContent(StringHelper.nullToEmpty(mainData.get("bankaccountnumber")));
            detail.appendChild(BANKACCOUNTNUMBER);

            Element CHARGEID = document.createElement("CHARGEID");
            CHARGEID.setTextContent(StringHelper.nullToEmpty(mainData.get("chargeid")));
            detail.appendChild(CHARGEID);

            Element PAYTYPECODE = document.createElement("PAYTYPECODE");
            PAYTYPECODE.setTextContent(StringHelper.nullToEmpty(mainData.get("paytypecode")));
            detail.appendChild(PAYTYPECODE);

            Element COSTS = document.createElement("COSTS");
            COSTS.setTextContent(StringHelper.nullToEmpty(mainData.get("costs")));
            detail.appendChild(COSTS);

            Element BUDGETITEMCODE = document.createElement("BUDGETITEMCODE");
            BUDGETITEMCODE.setTextContent("");
            detail.appendChild(BUDGETITEMCODE);


            if(!StringUtils.isEmpty(detailQuery)){
                List<Map<String, Object>> queryDetailList = pFormEasConfigMapper.getQueryDataForSql(detailQuery+" and temp.phid='"+phid+"'");
                if (queryDetailList == null || queryDetailList.size() == 0) {
                    return I8ResultUtil.error("明细未查询到数据.");
                }
                Element recmentlist = document.createElement("recmentlist");
                int detailCount = queryDetailList.size();
                for(int i=0;i<detailCount;i++){
                    Map<String,Object> detailData = queryDetailList.get(i);
                    //认领明细
                    Element recmentdetail = document.createElement("recmentdetail");

                    Element DETAILORGCODE = document.createElement("DETAILORGCODE");
                    DETAILORGCODE.setTextContent(StringHelper.nullToEmpty(detailData.get("detailorgcode")));
                    recmentdetail.appendChild(DETAILORGCODE);

                    Element DETAILBUDGETITEMDETAILCODE = document.createElement("DETAILBUDGETITEMDETAILCODE");
                    DETAILBUDGETITEMDETAILCODE.setTextContent("");
                    recmentdetail.appendChild(DETAILBUDGETITEMDETAILCODE);

                    Element DETAILAMOUNT = document.createElement("DETAILAMOUNT");
                    String detailamount = StringHelper.nullToEmpty(detailData.get("detailamount"));
                    DETAILAMOUNT.setTextContent(String.format("%.2f",Double.parseDouble(detailamount)));
                    recmentdetail.appendChild(DETAILAMOUNT);

                    Element DETAILDEPTCODE = document.createElement("DETAILDEPTCODE");
                    DETAILDEPTCODE.setTextContent("");
                    recmentdetail.appendChild(DETAILDEPTCODE);

                    Element DETAILCAPITALCATEGORYCODE = document.createElement("DETAILCAPITALCATEGORYCODE");
                    DETAILCAPITALCATEGORYCODE.setTextContent(StringHelper.nullToEmpty(detailData.get("detailcapitalcategorycode")));
                    recmentdetail.appendChild(DETAILCAPITALCATEGORYCODE);

                    Element DETAILCASHFLOWITEMCODE = document.createElement("DETAILCASHFLOWITEMCODE");
                    DETAILCASHFLOWITEMCODE.setTextContent("");
                    recmentdetail.appendChild(DETAILCASHFLOWITEMCODE);

                    Element PROJECTITEMCODE = document.createElement("PROJECTITEMCODE");
                    PROJECTITEMCODE.setTextContent(StringHelper.nullToEmpty(detailData.get("projectitemcode")));
                    recmentdetail.appendChild(PROJECTITEMCODE);

                    recmentlist.appendChild(recmentdetail);
                }
                detail.appendChild(recmentlist);
            }


            list.appendChild(detail);
            req.appendChild(list);
            MBS.appendChild(pub);
            MBS.appendChild(req);

            document.appendChild(MBS);
            //创建转换工厂，然后将创建的document转换输出到文件中或控制台
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            StringWriter stringWriter = new StringWriter();
            transformer.transform(new DOMSource(document), new StreamResult(stringWriter));
            String postDataXml = stringWriter.toString();//最终推送的xml数据

            uipLog.info("fc3RecTake", "同步保融","phid:"+phid+";推送:"+postDataXml);

            String postXml = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:out=\"http://outsystem.ats.com.cn\">\n" +
                    "   <soapenv:Header/>\n" +
                    "   <soapenv:Body>\n" +
                    "      <out:outSystemWS>\n" +
                    "         <out:in0><![CDATA["+postDataXml+"]]></out:in0>\n" +
                    "      </out:outSystemWS>\n" +
                    "   </soapenv:Body>\n" +
                    "</soapenv:Envelope>";
            StringEntity stringEntity = new StringEntity(postXml,"UTF-8");
            Header[] headers = new BasicHeader[]{
                    new BasicHeader("Content-type","application/xml")
            };
            // 调用webservice接口
            String xmlValue = HttpHelper.Post(mbsUrl+"/ws/outService.ws",stringEntity,headers);
            if (org.apache.commons.lang3.StringUtils.isNotBlank(xmlValue)) {
                xmlValue = xmlValue.substring(xmlValue.indexOf("<ns1:out>")+9,xmlValue.indexOf("</ns1:out>"));
                xmlValue = xmlValue.replaceAll("&lt;","<");
                uipLog.info("fc3RecTake", "同步保融","phid:"+phid+";返回:"+xmlValue);
                SAXReader reader = new SAXReader();
                org.dom4j.Document documentRtn = reader.read(new ByteArrayInputStream(xmlValue.getBytes("UTF-8")));
                Node respCode = documentRtn.selectSingleNode("//MBS//pub//RESPCODE");
                if("0".equals(respCode.getText())){
                    //指令接收成功
                    Node CLAISTATE = documentRtn.selectSingleNode("//MBS//resp//list//detail//CLAISTATE");
                    if("1".equals(CLAISTATE.getText())){
                        new Thread(() -> {
                            try {
                                Thread.sleep(1000);
                                String pushTime = sdf.format(nowTime);

                                //更新同步标志
                                UpdateWrapper updateWrapper = new UpdateWrapper();
                                updateWrapper.eq("phid", phid);
                                updateWrapper.set("user_push_br_flag","1");
                                updateWrapper.set("user_push_br_time",pushTime);
                                updateWrapper.set("user_push_br_msg","");
                                fc3RecTakeMapper.update(null,updateWrapper);


                            } catch (Exception e) {
                                uipLog.info("pushdata","更新同步标记异常:",e.getMessage());
                            }
                        }).start();
                        return I8ResultUtil.success("推送成功.");
                    }else{
                        Node CLAIMESSAGES = documentRtn.selectSingleNode("//MBS//resp//list//detail//CLAIMESSAGES");
                        String resMsg = CLAIMESSAGES.getText();
                        new Thread(() -> {
                            try {
                                Thread.sleep(1000);
                                String pushTime = sdf.format(nowTime);

                                //更新同步标志
                                UpdateWrapper updateWrapper = new UpdateWrapper();
                                updateWrapper.eq("phid", phid);
                                updateWrapper.set("user_push_br_flag","0");
                                updateWrapper.set("user_push_br_time",pushTime);
                                updateWrapper.set("user_push_br_msg",resMsg);
                                fc3RecTakeMapper.update(null,updateWrapper);


                            } catch (Exception e) {
                                uipLog.info("pushdata","更新同步标记异常:",e.getMessage());
                            }
                        }).start();

                        return I8ResultUtil.error("推送返回:"+resMsg);
                    }
                }else{
                    Node respMsg = documentRtn.selectSingleNode("//MBS//pub//RESPMSG");
                    String resMsg = respMsg.getText();
                    new Thread(() -> {
                        try {
                            Thread.sleep(1000);
                            String pushTime = sdf.format(nowTime);

                            //更新同步标志
                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("phid", phid);
                            updateWrapper.set("user_push_br_flag","0");
                            updateWrapper.set("user_push_br_time",pushTime);
                            updateWrapper.set("user_push_br_msg",resMsg);
                            fc3RecTakeMapper.update(null,updateWrapper);


                        } catch (Exception e) {
                            uipLog.info("pushdata","更新同步标记异常:",e.getMessage());
                        }
                    }).start();
                    return I8ResultUtil.error("推送返回:"+resMsg);
                }
            }else{
                return I8ResultUtil.error("推送返回为空");
            }


        }catch (Exception ex){
            return I8ResultUtil.error("同步异常:"+ex.getMessage());
        }
    }
}
