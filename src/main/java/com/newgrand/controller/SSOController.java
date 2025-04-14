package com.newgrand.controller;

import cn.hutool.core.codec.Base64Decoder;
import com.alibaba.druid.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.PFormSSOConfigMapper;
import com.newgrand.model.Fg3User;
import com.newgrand.mapper.Fg3UserMapper;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.model.PFormSSOConfig;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.SignatureTookKit;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.HttpsHelper;
import com.newgrand.utils.ncc.SSLUtil;
import com.newgrand.utils.security.OaAES;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * @Author: zhanglixin
 * @Data: 2022/11/17 9:14
 * @Description: TODO
 */
@Slf4j
@Api(tags = "i8单点登录接口")
@RestController
@RequestMapping("/SSO")
public class SSOController {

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

    @Autowired
    private Fg3UserMapper fg3UserMapper;

    @Autowired
    private UIPCommonMapper uipCommonMapper;
    @Autowired
    private UipLog uipLog;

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
    @Autowired
    private PFormSSOConfigMapper pFormSSOConfigMapper;

    @RequestMapping("/wfmsg")
    public void Wfmsg(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String logid = request.getParameter("logid");
        String database = request.getParameter("database");
        String orgid = request.getParameter("orgid");
        String openUrl = request.getParameter("openUrl");
        String urlTitle = request.getParameter("urlTitle");
        String openAlone = request.getParameter("openAlone");
        openUrl = URLEncoder.encode(openUrl, "UTF-8");

        QueryWrapper<Fg3User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userno",logid);
        Fg3User fg3User = fg3UserMapper.selectOne(queryWrapper);

        if (fg3User == null) {
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.println("用户不存在");
        } else {
            String userPwdStr = fg3User.getPwd();
            if (userPwdStr == null) {
                userPwdStr = "";
            } else {
                userPwdStr = java.net.URLEncoder.encode(userPwdStr, "utf-8");
            }
            String url = i8Url + "/Sup/NG3WebLogin/SignLogin?logid=" + logid + "&pwd=" + userPwdStr + "&database=" + database + "&orgid="+orgid+"&openUrl="+openUrl+"&urlTitle="+urlTitle+"&openAlone="+openAlone;
            //dbLog.info("wfmsg", "单点返回url：" + url);
            response.sendRedirect(url);
        }
    }

    @RequestMapping("/login")
    public void Login(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String logid = request.getParameter("loginid");
            String timestamp = request.getParameter("ts");
            String sign = request.getParameter("token");
            /*
            String queryParam = request.getQueryString();//通过这种方法可以解决传过来的参数 接收到时乱码的问题
            Map<String, Object> map = new HashMap<String, Object>();
            String[] keyValues = queryParam.split("&");
            for (int i = 0; i < keyValues.length; i++) {
                String key = keyValues[i].substring(0, keyValues[i].indexOf("="));
                String value = keyValues[i].substring(keyValues[i].indexOf("=") + 1);
                map.put(key, value);
            }
            String logid = map.get("loginid").toString();
            logid = URLDecoder.decode(logid,"GB2312");
            String timestamp = map.get("ts").toString();
            String sign = map.get("token").toString();
            */
            uipLog.info("login", "单点登录:","loginid:"+logid+";ts:"+timestamp+";token:"+sign);
            // logid||timestamp||oaSSOi8Secret
            OaAES oaAES = new OaAES(oaSSOi8Secret);
            String decryptInfo = oaAES.decode(sign);
            //decryptInfo = URLDecoder.decode(decryptInfo,"GB2312");
            String[] decryptArr = decryptInfo.split("\\|");
            if(decryptArr.length!=3){
                response.setContentType("text/html;charset=utf-8");
                PrintWriter out = response.getWriter();
                out.println("加密传参有误");
                return;
            }
            if(!logid.equals(decryptArr[0])){
                response.setContentType("text/html;charset=utf-8");
                PrintWriter out = response.getWriter();
                out.println(logid+"传参用户不合法.");
                return;
            }

            QueryWrapper<Fg3User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_easloginid",logid);
            Fg3User fg3User = fg3UserMapper.selectOne(queryWrapper);

            if (fg3User == null) {
                response.setContentType("text/html;charset=utf-8");
                PrintWriter out = response.getWriter();
                out.println("用户不存在");
                return;
            } else {
                logid = fg3User.getUserno();//后续逻辑都用i8的登录账号
                if("1".equals(fg3User.getMucpwd())){
                    UpdateWrapper updateWrapper = new UpdateWrapper();
                    updateWrapper.eq("phid", fg3User.getPhid());
                    updateWrapper.set("mucpwd",  0);
                    fg3UserMapper.update(null,updateWrapper);
                }
                String userPwdStr = fg3User.getPwd();
                if (userPwdStr == null) {
                    userPwdStr = "";
                } else {
                    userPwdStr = java.net.URLEncoder.encode(userPwdStr, "utf-8");
                }
                String funUrl = request.getParameter("funUrl");
                String openUrl = "";
                if(!StringUtils.isEmpty(funUrl)){
                    QueryWrapper<PFormSSOConfig> pFormSSOConfigQueryWrapper = new QueryWrapper<>();
                    pFormSSOConfigQueryWrapper.eq("u_ssoid","funUrl");
                    List<PFormSSOConfig> pFormSSOConfigList = pFormSSOConfigMapper.selectList(pFormSSOConfigQueryWrapper);
                    if(pFormSSOConfigList!=null&&pFormSSOConfigList.size()>0){
                        PFormSSOConfig pFormSSOConfig = pFormSSOConfigList.get(0);
                        String url = pFormSSOConfig.getUSSourl();
                        if (url.startsWith("/")) {
                            url = url.substring(1);
                        }//统一去掉第一个斜杠
                        openUrl = URLEncoder.encode(url, "UTF-8");
                    }else{
                        response.setContentType("text/html;charset=utf-8");
                        PrintWriter out = response.getWriter();
                        out.println("未找到该功能点配置信息");
                        return;
                    }
                }
                String url = i8Url + "/Sup/NG3WebLogin/SignLogin?logid=" + logid + "&pwd=" + userPwdStr + "&database=" + databaseName + "&orgid=&openUrl="+openUrl+"&urlTitle=&openAlone="+false;
                //
                //url = "ngChrome://cmd&url="+url;//用i8专用浏览器打开
                //uipLog.info("login", "单点返回url:",url);
                response.sendRedirect(url);
            }
        }catch (Exception ex){
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.println("i8单点登录异常:"+ex.getMessage());
            return;
        }

    }

    @RequestMapping("/loginSgms")
    public void LoginSgms(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String userid = request.getParameter("userid");
        uipLog.info("login", "获取到的userid",userid);
        if(StringUtils.isEmpty(userid)){
            response.sendRedirect(oaUrl);
            return;
        }

        QueryWrapper<Fg3User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userno",userid);
        Fg3User fg3User = fg3UserMapper.selectOne(queryWrapper);

        if (fg3User == null) {
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.println("用户不存在");
            return;
        } else {
            if("1".equals(fg3User.getMucpwd())){
                UpdateWrapper updateWrapper = new UpdateWrapper();
                updateWrapper.eq("phid", fg3User.getPhid());
                updateWrapper.set("mucpwd",  0);
                fg3UserMapper.update(null,updateWrapper);
            }

            String cellphone = fg3User.getMobileno();
            String url = i8Url + "/Xzgonglu/static/index.html?cellphone=" + cellphone;
            //dbLog.info("wfmsg", "单点返回url：" + url);

//            String url = i8Url + "/Xzgonglu/Sgms/query?cellphone=" + cellphone;
            response.sendRedirect(url);
            return;
        }
    }

    @RequestMapping("/nccView")
    public void NCCView(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String user_code = request.getParameter("user_code");
            String billid = request.getParameter("billid");
            String billtype = request.getParameter("billtype");

            uipLog.info("login", "单点登录:", "user_code:" + user_code + ";billid:" + billid + ";billtype:" + billtype);
            //String security = getWriteStr(user_code);
            String tokenUrl = nccUrl + "/service/genThirdPartyAccessToken?type=default&dsname=" + nccDsname
                    + "&usercode=" + user_code
                    + "&client_id=" + nccClientId
                    + "&security=" + URLEncoder.encode(getSecurity(user_code), "UTF-8")
                    + "&busicentercode=" + nccBizCenter;
            uipLog.info("login", "单点登录tokenUrl:", tokenUrl);

            String token = HttpsHelper.Get(tokenUrl, null);

            uipLog.info("login", "登录token", token);

            String url = nccUrl + "/service/ssologin?user_code=" + user_code +
                    "&billid=" + billid + "&billtype=" + billtype + "&token=" + token;

            uipLog.info("login", "单点登录url:", url);
            response.sendRedirect(url);

        }catch (Exception ex){
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.println("单点登录NCC异常:"+ex.getMessage());
            return;
        }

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

    @RequestMapping({"/phoneOrgCodeLogin"})
    public void phoneOrgCodeLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String userid = request.getParameter("userid");
        this.uipLog.info("login", "获取到的userid", userid);
        if (StringUtils.isEmpty(userid)) {
            response.sendRedirect(this.oaUrl);
        } else {
            QueryWrapper<Fg3User> fg3UserQueryWrapper = new QueryWrapper();
            fg3UserQueryWrapper.eq("userno", userid);
            Fg3User fg3User = (Fg3User)this.fg3UserMapper.selectOne(fg3UserQueryWrapper);
            if (fg3User == null) {
                response.setContentType("text/html;chatset=utf-8");
                PrintWriter out = response.getWriter();
                out.println("用户不存在！");
            } else {
                if ("1".equals(fg3User.getMucpwd())) {
                    UpdateWrapper updateWrapper = new UpdateWrapper();
                    updateWrapper.eq("phid", fg3User.getPhid());
                    updateWrapper.set("mucped", 0);
                    this.fg3UserMapper.update((Fg3User) null, updateWrapper);
                }

                String cellphone = fg3User.getMobileno();
                String url = this.sgmsUrl + "/sgms/phoneOrgCodeLogin?cellphone=" + cellphone;
                response.sendRedirect(url);
            }
        }
    }

    @RequestMapping({"/entityId"})
    public void entityId(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String cellphone = request.getParameter("cellphone");
        if (StringUtils.isEmpty(id)) {
            response.sendRedirect(this.oaUrl);
        } else {
            String url = this.sgmsUrl + "/sgms/phoneOrgCodeLogin?cellphone=" + cellphone + "&redirectUrl=" + this.sgmsUrl + "/sgms/device/detail?id=" + id;
            response.sendRedirect(url);
        }
    }
}
