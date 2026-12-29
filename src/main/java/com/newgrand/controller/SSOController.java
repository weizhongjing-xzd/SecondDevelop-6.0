package com.newgrand.controller;

import cn.hutool.http.webservice.SoapClient;
import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.domain.model.Fg3User;
import com.newgrand.domain.model.FgOrglist;
import com.newgrand.domain.model.HrEpmMain;
import com.newgrand.domain.model.Secuser;
import com.newgrand.mapper.Fg3OrglistMapper;
import com.newgrand.mapper.Fg3UserMapper;
import com.newgrand.mapper.HrEpmMainMapper;
import com.newgrand.mapper.SecuserMapper;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.security.I8DESUtil;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.http.Header;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigInteger;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.System.out;

/**
 * @Author: zhanglixin
 * @Data: 2022/11/17 9:14
 * @Description: TODO
 */
@Slf4j
@Api(tags = "i8单点登录接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/SSO")
public class SSOController {

    @Value("${i8.url}")
    private String i8Url;

    @Value("${i8.databaseName}")
    private String databaseName;

    @Value("${i8.database}")
    private String database;

    @Value("${i8.deskey}")
    private String i8Deskey;

    @Value("${oa.url}")
    private String oaUrl;

    private SecuserMapper secuserMapper;
    private Fg3UserMapper fg3UserMapper;

    private HrEpmMainMapper hrEpmMainMapper;
    final JdbcTemplate jdbcTemplate;
    final Fg3OrglistMapper fg3OrglistMapper;
    private UipLog uipLog;

    @RequestMapping("/scanDevice")
    public void scanDeviceAdd(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String type = request.getParameter("type");
        String url = "http://i8.etonechina.com/eton-h5/?id="+id;
        response.sendRedirect(url);
    }

    @RequestMapping("/deviceRepairRecord")
    public void deviceRepairRecord(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String url = "http://appserver.netcall.cc/EnterpriseInfoService/wechat/pages/6.3/React/?NGCorpId=760742&userid=002241&module=CUSTOMDNEW&platform=h5&requestType=CUSTOM&productVersion=6.3&routeType=&busType=EFORM9000000258&env=&enterpriseNo=760742&userName=002241&accountNo=0001&oType=view&id="+id;
        response.sendRedirect(url);
    }

    @RequestMapping("/addDeviceDJ")
    public void addDeviceDJ(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String url = "http://appserver.netcall.cc/EnterpriseInfoService/wechat/pages/6.3/React/?NGCorpId=760742&userid=002241&module=CUSTOMDNEW&platform=h5&requestType=CUSTOM&productVersion=6.3&routeType=&busType=sbdjb&env=&enterpriseNo=760742&userName=002241&accountNo=0001&oType=add&u_id="+id;
        response.sendRedirect(url);
    }

    @RequestMapping("/addDeviceRepair")
    public void addDeviceRepair(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String url = "http://appserver.netcall.cc/EnterpriseInfoService/wechat/pages/6.3/React/?NGCorpId=760742&userid=002241&module=CUSTOMDNEW&platform=h5&requestType=CUSTOM&productVersion=6.3&routeType=&busType=EFORM9000000258&env=&enterpriseNo=760742&userName=002241&accountNo=0001&oType=add&u_id="+id;
        response.sendRedirect(url);
    }

    @RequestMapping("/login")
    public void Login(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            com.alibaba.fastjson2.JSONObject ssoJO = new com.alibaba.fastjson2.JSONObject();
            ssoJO.put("orgCode", "i8c_standard");
            ssoJO.put("userCode", "ljh");
            ssoJO.put("encodePwd", "1");
            ssoJO.put("pwd", "c23cefa6e44f975bbcccd59501da06f9");
            ssoJO.put("uCode", database);
            ssoJO.put("clientLanguage", "zh-CN");
            ssoJO.put("openAlone", "false");
            ssoJO.put("openUrl", "");
            ssoJO.put("schemeId", "");
            ssoJO.put("createTime", "");
            ssoJO.put("redirectHost", i8Url);
            byte[] bytes = I8DESUtil.encryptDesToByte(ssoJO.toJSONString(), i8Deskey);
            String param = new BigInteger(1, bytes).toString(16);
            String url = i8Url + "/SUP/Login/ssoLogin?param=" + param;
            response.sendRedirect(url);

        } catch (Exception e) {
            uipLog.info("login", "单点登录程序异常", e.getMessage());
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("<script>alert('" + e.getMessage() + "');</script>");
        }
    }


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
        queryWrapper.eq("userno", logid);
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
                userPwdStr = URLEncoder.encode(userPwdStr, "utf-8");
            }
//            String url = i8Url + "/Sup/NG3WebLogin/SignLogin?logid=" + logid + "&pwd=" + userPwdStr + "&database=" + database + "&orgid=" + orgid + "&openUrl=" + openUrl + "&urlTitle=" + urlTitle + "&openAlone=" + openAlone;
            String loginfo = "logid=" + logid + "$@$pwd=" + userPwdStr + "$@$database=" + database.replace("NG", "") + "$@$orgid=" + orgid + "$@$openUrl=" + openUrl + "$@$urlTitle=" + urlTitle + "$@$openAlone=" + openAlone;
            String url = i8Url + "/sup/NG3WebLogin/SSOLogin?loginfo=" + URLDecoder.decode(useWebservice(loginfo)).replace("$urlcompress$", "");
            //dbLog.info("wfmsg", "单点返回url：" + url);
            response.sendRedirect(url);
        }
    }


    @RequestMapping("/logino")
    public void Logino(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String ticket = request.getParameter("ticket");
        try {

            String userName = "kateryi";
            String pwd = "Kater.yi0306";
            String tokenUrl = "http://report.etonechina.com:8075/webroot/decision/login/cross/domain?validity=-1&fine_username=" + userName + "&fine_password=" + pwd;
            String redirectUrl = "http://report.etonechina.com:8075/webroot/decision/login";
            OkHttpClient client = new OkHttpClient().newBuilder()
                    .build();
            Request redirectRequest = new Request.Builder()
                    .url(tokenUrl)
                    .addHeader("Content-Type", "application/json")
                    .build();
            try {
                Response r = client.newCall(redirectRequest).execute();
                String rawResponse = r.body().string();
                Pattern pattern = Pattern.compile("^callback\\((.*)\\)$");
                Matcher matcher = pattern.matcher(rawResponse);
                if (matcher.find()) {
                    String jsonStr = matcher.group(1);
                    JSONObject ret = JSONObject.parseObject(jsonStr);
                    System.out.println("Access Token: " + ret.get("accessToken"));
                    System.out.println("URL: " + ret.get("url"));
                    String token = ret.getString("accessToken");
                    redirectUrl = ret.getString("url");
                    Cookie cookie = new Cookie("Authorization",  URLEncoder.encode("Bearer " +token, "UTF-8"));
                    cookie.setPath("/");
                    cookie.setHttpOnly(true);
                    response.addCookie(cookie);
                    response.sendRedirect(redirectUrl);
                }else{
                    response.sendRedirect(redirectUrl);
                }

            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        } catch (Exception ex) {
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.println("接口异常:" + ex.getMessage());
            return;
        }
    }

    /**
     * 5.1登录串编码
     * @param info
     * @return
     */
    public String useWebservice(String info) {
        //创建soap客户端
        SoapClient soapclient = SoapClient.create(i8Url + "/i6Service/NGExternalService.asmx")
                // 设置请求头
                .header("SOAPAction", "http://tempuri.org/INGExternalService/SSOUrlCompress")
                //设置调用方法名称以及命名空间
                .setMethod("SSOUrlCompress", "http://tempuri.org/")
                .setParam("input", info, false);
        String result = soapclient.send(false);
        System.out.println(result);
        //截取返回
        int start = result.indexOf("<SSOUrlCompressResult>");
        int end = result.indexOf("</SSOUrlCompressResult>");
        if (start == -1 || end == -1) {
            throw new RuntimeException("请求WS文件没有返回文件");
        } else {
            return result.substring(start + ("<SSOUrlCompressResult>").length(), end);
        }
    }

    /**
     * 单点登录到收票
     */
    @GetMapping("/AttachView")
    public void attachView(HttpServletRequest request, HttpServletResponse response) throws IOException {
        /*
          1.校验code
         */
        String logid = request.getParameter("logid");
        QueryWrapper<Fg3User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userno", logid);
        Fg3User fg3User = fg3UserMapper.selectOne(queryWrapper);

        if (fg3User == null) {
            response.setContentType("text/html;charset=utf-8");
            PrintWriter out = response.getWriter();
            out.println("用户不存在");
        } else {
            if ("1".equals(fg3User.getMucpwd())) {
                UpdateWrapper updateWrapper = new UpdateWrapper();
                updateWrapper.eq("phid", fg3User.getPhid());
                updateWrapper.set("mucpwd", 0);
                fg3UserMapper.update(null, updateWrapper);
            }
            String userPwdStr = fg3User.getPwd();
            if (userPwdStr == null) {
                userPwdStr = "";
            } else {
                userPwdStr = URLEncoder.encode(userPwdStr, "utf-8");
            }

            /*
                2.网页端跳转的url
             */
            String openUrl = "I8/ITM/INV/InvoBill/InvoBillList?showType=439";
            String loginfo = "logid=" + fg3User.getUserno() + "$@$pwd=" + userPwdStr + "$@$database=" +
                    databaseName.replace("NG", "") + "$@$orgid=" + fg3User.getCurOrgid() +
                    "$@$openUrl=" + openUrl + "$@$urlTitle=" + "$@$openAlone=false";
            log.info("拼接成的loginfo为: {}", loginfo);
            String url = i8Url + "/sup/NG3WebLogin/SSOLogin?loginfo=" +
                    URLDecoder.decode(useWebservice(loginfo)).replace("$urlcompress$", "");
            log.info("拼接成的url为: {}", url);

            /*
                3.客户端跳转的url
                ngIeLoginfo为跳转的登录串
                    -- dbserver: 数据库服务器名
                    -- accout: 数据库名(去掉ng前缀, 比如数据库为ng0001, 则传0001)
                    -- ocode: 组织号
                    -- logid: 操作员号
                    -- pwd: 密码,默认为空
                    -- language: 语言(默认是：zh - cn)
                    -- hidmainform: 是否隐藏主窗口(1表示要隐藏，0表示不隐藏)
                    -- otherparam: 其他参数，用于一些特殊用途(基本不用管)
                    -- funtionurl : 功能菜单的url
             */
            String functionUrl = "I8/ITM/INV/InvoBill/InvoBillList";
            /*
                1.account取I8左下角的账套
                2.ocode取左下角的组织
                3.functionUrl指的是你想要跳转到的页面对应的链接
                4.epwd取操作员密码
             */
            String ngIeLoginfo = "dbserver=$@$accout=0001$@$ocode=DLJS$@$logid=" + fg3User.getUserno() +
                    "$@$pwd=$@$language=zh-cn$@$hidmainform=0$@$funtionurl=" + functionUrl + "$@$epwd=" +
                    fg3User.getPwd();

            JSONObject body = new JSONObject();
            //i8地址
            body.put("ssoUrl", i8Url);
            //单点登录串
            body.put("LogInInfo", ngIeLoginfo);
            //加密狗号(见于产品的 关于->序列号)
            body.put("DeptInfo", "760480");
            //注意要NGIE开头
            String NGIEUrl = "NGIE://" + Base64.getEncoder().encodeToString(JSONObject.toJSONString(body).getBytes(StandardCharsets.UTF_8));
            log.info("编码前的ngieUrl: {}", JSONObject.toJSONString(body));
            log.info("拼接成的NGIEUrl: {}", NGIEUrl);
            response.sendRedirect(NGIEUrl);
        }
    }
}
