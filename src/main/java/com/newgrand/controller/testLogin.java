package com.newgrand.controller;

import cn.hutool.core.codec.Base64Decoder;
import com.newgrand.mapper.Fg3UserMapper;
import com.newgrand.mapper.PFormSSOConfigMapper;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.SignatureTookKit;
import com.newgrand.utils.i8util.HttpsHelper;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.PrintWriter;
import java.net.URLEncoder;

public class testLogin {
    @Value("${i8.url}")
    private String i8Url;

    @Value("${oa.url}")
    private String oaUrl;

    @Value("${sgms.url}")
    private String sgmsUrl;

    @Value("${i8.databaseName}")
    private String databaseName;

    @Value("${oa.ssoi8Secret}")
    private String oaSSOi8Secret;

    @Value("${ncc.biz_center}")
    private String nccBizCenter;

    @Value("${ncc.client_id}")
    private String nccClientId;

    @Value("${ncc.dsname}")
    private String nccDsname;

    @Value("${ncc.clientSecurity}")
    private String nccClientSecurity;

    @Value("${ncc.url}")
    private String nccUrl;
    public String user_code;
    public String billid;
    public String billtype;

    public testLogin(String user_code, String billid, String billtype) {
        this.user_code = user_code;
        this.billid = billid;
        this.billtype = billtype;
    }

    public void nccView(testLogin test) throws Exception {
        String user_code = test.user_code;
        String billid = test.billid;
        String billtype = test.billtype;

        //String security = getWriteStr(user_code);
        String tokenUrl = "https://222.187.43.84:36922/service/genThirdPartyAccessToken?type=default&dsname=jkdata&usercode=" + user_code
                + "&client_id=xzd&security=" + URLEncoder.encode(getSecurity(user_code), "UTF-8")
                + "&busicentercode=001";


        String token = HttpsHelper.Get(tokenUrl, null);
        System.out.println(token);
    }

    public String getSecurity(String usercode) throws Exception {
        String ts = (System.currentTimeMillis() + "").substring(0, 6);
        String keys = usercode + nccClientSecurity + ts;
        String security = new Base64().encodeToString(SignatureTookKit.digestSign(usercode.getBytes("UTF-8"), keys.getBytes("UTF-8")));

        boolean isPass = SignatureTookKit.digestVerify(usercode.getBytes("UTF-8"), keys.getBytes("UTF-8"), Base64Decoder.decode(security));
        if (!isPass) {
            throw new Exception("security验证失败，请重试或者联系管理员！");
        }
        return security;

        //return param.replaceAll("\\+", "%2B");
    }

    public static void main(String[] args) throws Exception {
        testLogin test1 = new testLogin("yanzhengyun19840715", "1001C1100000009N8DO9", "F3-Cxx-YFFK-F3-03");

        String ts = (System.currentTimeMillis() + "").substring(0, 6);
        String keys = test1.user_code + "dee656e3c1" + ts;
        String security = new Base64().encodeToString(SignatureTookKit.digestSign(test1.user_code.getBytes("UTF-8"), keys.getBytes("UTF-8")));

        boolean isPass = SignatureTookKit.digestVerify(test1.user_code.getBytes("UTF-8"), keys.getBytes("UTF-8"), Base64Decoder.decode(security));
        if (!isPass) {
            throw new Exception("security验证失败，请重试或者联系管理员！");
        }
        System.out.println(security);
    }


}
