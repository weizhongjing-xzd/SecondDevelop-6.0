package com.newgrand.utils;

import ch.qos.logback.classic.Logger;
import com.newgrand.service.impl.UipLog;
//import nccloud.open.api.auto.token.cur.utils.APICurUtils;
//import nccloud.open.api.auto.token.itf.IAPIUtils;
import com.newgrand.utils.ncc.IAPIUtils;
import com.newgrand.utils.ncc.APICurUtils;
import com.newgrand.utils.ncc.SSLUtil;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @Author: zhanglixin
 * @Data: 2024/12/19 19:17
 * @Description: TODO
 */
@Service
public class NccUtils {
    private static Logger logger = (Logger) LoggerFactory.getLogger(NccUtils.class);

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

    @Autowired
    private UipLog uipLog;

    public String PostMethod(String url, String body) throws Exception {
        SSLUtil.disableSSLVerification();
        IAPIUtils util = null;
        util =  new APICurUtils();//2021.05版本及以后版本
        util.init(nccIp, nccPort, nccBizCenter, nccClientId, nccClientSecret, nccPubKey, nccUsername, null);//初始化参数
        String token = util.getToken();
        //uipLog.info("pushdata","token:",token);
        //"nccloud/api/riaorg/orgmanage/org/queryOrgByCode"
        util.setApiUrl(url);
        return util.getAPIRetrun(token, body);
    }
}
