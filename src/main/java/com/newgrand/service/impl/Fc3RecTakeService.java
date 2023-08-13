package com.newgrand.service.impl;

import com.newgrand.model.I8ReturnModel;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.I8ResultUtil;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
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

            Element CLAIURID = document.createElement("CLAIURID");
            CLAIURID.setTextContent("");
            detail.appendChild(CLAIURID);

            Element BANKACCOUNTNUMBER = document.createElement("BANKACCOUNTNUMBER");
            BANKACCOUNTNUMBER.setTextContent("");
            detail.appendChild(BANKACCOUNTNUMBER);

            Element CHARGEID = document.createElement("CHARGEID");
            CHARGEID.setTextContent("");
            detail.appendChild(CHARGEID);

            Element PAYTYPECODE = document.createElement("PAYTYPECODE");
            PAYTYPECODE.setTextContent("");
            detail.appendChild(PAYTYPECODE);

            Element COSTS = document.createElement("COSTS");
            COSTS.setTextContent("");
            detail.appendChild(COSTS);

            Element BUDGETITEMCODE = document.createElement("BUDGETITEMCODE");
            BUDGETITEMCODE.setTextContent("");
            detail.appendChild(BUDGETITEMCODE);


            Element recmentlist = document.createElement("recmentlist");
            //认领明细
            Element recmentdetail = document.createElement("recmentdetail");

            Element DETAILORGCODE = document.createElement("DETAILORGCODE");
            DETAILORGCODE.setTextContent("");
            recmentdetail.appendChild(DETAILORGCODE);

            Element DETAILBUDGETITEMDETAILCODE = document.createElement("DETAILBUDGETITEMDETAILCODE");
            DETAILBUDGETITEMDETAILCODE.setTextContent("");
            recmentdetail.appendChild(DETAILBUDGETITEMDETAILCODE);

            Element DETAILAMOUNT = document.createElement("DETAILAMOUNT");
            DETAILAMOUNT.setTextContent("");
            recmentdetail.appendChild(DETAILAMOUNT);

            Element DETAILDEPTCODE = document.createElement("DETAILDEPTCODE");
            DETAILDEPTCODE.setTextContent("");
            recmentdetail.appendChild(DETAILDEPTCODE);

            Element DETAILCAPITALCATEGORYCODE = document.createElement("DETAILCAPITALCATEGORYCODE");
            DETAILCAPITALCATEGORYCODE.setTextContent("");
            recmentdetail.appendChild(DETAILCAPITALCATEGORYCODE);

            Element DETAILCASHFLOWITEMCODE = document.createElement("DETAILCASHFLOWITEMCODE");
            DETAILCASHFLOWITEMCODE.setTextContent("");
            recmentdetail.appendChild(DETAILCASHFLOWITEMCODE);

            Element PROJECTITEMCODE = document.createElement("PROJECTITEMCODE");
            PROJECTITEMCODE.setTextContent("");
            recmentdetail.appendChild(PROJECTITEMCODE);

            recmentlist.appendChild(recmentdetail);

            detail.appendChild(recmentlist);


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
            StringEntity stringEntity = new StringEntity(postDataXml,"UTF-8");
            Header[] headers = new BasicHeader[1];
            headers[0] = new BasicHeader("Content-type","application/xml");
            String rtnMsg = HttpHelper.Post(mbsUrl+"/",stringEntity,headers);
            uipLog.info("fc3RecTake", "同步保融","phid:"+phid+";返回:"+rtnMsg);
            SAXReader reader = new SAXReader();
            org.dom4j.Document rtnDoc = reader.read(new ByteArrayInputStream(rtnMsg.getBytes("UTF-8")));
            org.dom4j.Element root = rtnDoc.getRootElement();
            String isOk = root.attributeValue("successful");



            return I8ResultUtil.success("推送成功.");
        }catch (Exception ex){
            return I8ResultUtil.error("同步异常:"+ex.getMessage());
        }
    }
}
