package com.newgrand.controller;

import com.alibaba.fastjson.JSONObject;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.service.AttachmentService;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.i8util.EASTokenHelper;
import com.newgrand.utils.i8util.HttpHelper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import nccloud.open.api.auto.token.cur.utils.APICurUtils;
import nccloud.open.api.auto.token.itf.IAPIUtils;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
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

    @Autowired
    private AttachmentService attachmentService;

    @Value("${ncc.yxUrl}")
    private String yxUrl;

    @RequestMapping(value = "/getdatatest", method = RequestMethod.GET)
    public @ResponseBody
    Object GetDataTest() throws Exception {
        try{
            Header[] headers = new BasicHeader[]{
                    new BasicHeader("Content-type","application/json")
            };
            String fileData = attachmentService.GetFile("126230627028815","FC3_OTHERPAY_PC","c_pfc_attachment","办公用品入库.img.pdf");
            JSONObject fileJO = new JSONObject();
            fileJO.put("fileName","办公用品入库.img.pdf");
            fileJO.put("businessSerialNo","1001C2100000006X9HON");
            fileJO.put("source","XZD");

            //BASE64Decoder decoder = new BASE64Decoder();
            //byte[] bytes =  decoder.decodeBuffer(fileData);
            fileJO.put("contents",fileData);//Arrays.toString(bytes)
            //上传文件
            StringEntity stringEntityFile = new StringEntity(fileJO.toJSONString(),"UTF-8");
            String result = HttpHelper.Post(yxUrl+"/imageUploadServices/imagesByOthers",stringEntityFile,headers);
            /*
            JSONObject jo = new JSONObject();
            String pushdata = "{\"pk_group\":\"1\",\"scomment\":\"API输入\",\"pk_deptid\":\"9999-01\",\"isflowbill\":\"\",\"approvestatus\":\"-1\",\"isinit\":\"N\",\"pk_currtype\":\"CNY\",\"billclass\":\"fk\",\"pk_org\":\"9999\",\"syscode\":\"0\",\"accessorynum\":10,\"def30\":\"\",\"settleflag\":\"\",\"rate\":\"1\",\"supplier\":\"00412\",\"globalrate\":\"1\",\"local_money\":\"7198.000000\",\"creator\":\"tsj\",\"globallocal\":\"7198.000000\",\"pk_tradetype\":\"F3-Cxx-YFFK-F3-04\",\"billstatus\":\"-1\",\"grouplocal\":\"7198.000000\",\"objtype\":\"1\",\"effectstatus\":\"0\",\"pk_psndoc\":\"tsj\",\"money\":\"7198.000000\",\"billmaker\":\"tsj\",\"grouprate\":\"1\",\"def47\":\"\",\"billdate\":\"2024-12-11\",\"pk_deptid_v\":\"\",\"pk_org_v\":\"\",\"billno\":\"\",\"items\":[{\"pk_group\":\"1\",\"recaccount\":\"\",\"pk_deptid\":\"9999-01\",\"def80\":\"\",\"def32\":\"1001C1100000001VIXRQ\",\"price\":\"7198.000000\",\"supplier\":\"00036\",\"def37\":\"\",\"pk_balatype\":\"13\",\"pk_subjcode\":\"029503\",\"taxrate\":9,\"objtype\":\"1\",\"ocal_tax_cr\":\"594.330000000000\",\"def70\":\"\",\"def61\":\"\",\"def62\":\"\",\"def68\":\"\",\"def26\":\"\",\"src_billtype\":\"\",\"globaldebit\":\"7198.000000\",\"scomment\":\"API输入\",\"pk_currtype\":\"CNY\",\"taxcodeid\":\"CN09\",\"billclass\":\"fk\",\"def60\":\"\",\"money_de\":\"7198.000000\",\"def50\":\"\",\"payaccount\":\"\",\"rate\":\"1\",\"def55\":\"\",\"def57\":\"\",\"local_notax_de\":\"6603.6700000000\",\"def59\":\"\",\"def18\":\"\",\"globalrate\":\"1\",\"contractno\":\"\",\"def40\":\"\",\"def41\":\"\",\"def42\":\"\",\"pk_psndoc\":\"tsj\",\"material\":\"\",\"def43\":\"\",\"grouprate\":\"1\",\"checkno\":\"\",\"quantity_de\":\"1\",\"pk_deptid_v\":\"\",\"local_money_de\":\"7198.000000\",\"invoiceno\":\"\",\"groupdebit\":\"7198.000000\",\"customer\":\"00412\",\"def6\":\"53010201\"}],\"pk_billtype\":\"F3\"}";
            IAPIUtils util = null;
            util = new APICurUtils();//2021.05版本及以后版本
            util.init(nccIp, nccPort, nccBizCenter, nccClientId, nccClientSecret, nccPubKey, nccUsername, null);//初始化参数
            String token = util.getToken();
            util.setApiUrl("nccloud/api/arap/recbill/insert");
            String result = util.getAPIRetrun(token, pushdata);
            */
            return result;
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
