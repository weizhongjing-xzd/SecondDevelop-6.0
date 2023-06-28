package com.newgrand.controller;

import cn.hutool.http.webservice.SoapClient;
import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.domain.model.Fg3User;
import com.newgrand.domain.model.Secuser;
import com.newgrand.mapper.Fg3UserMapper;
import com.newgrand.mapper.SecuserMapper;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.service.impl.UipLog;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.Base64;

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

    @Value("${i8.databaseName}")
    private String databaseName;

    @Value("${oa.url}")
    private String oaUrl;

    @Value("${i6p.url}")
    private String i6pUrl;

    @Value("${i6p.esn}")
    private String i6pEsn;

    @Autowired
    private Fg3UserMapper fg3UserMapper;

    @Autowired
    private SecuserMapper secuserMapper;

    @Autowired
    private UIPCommonMapper uipCommonMapper;
    @Autowired
    private UipLog uipLog;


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

    @RequestMapping("/login")
    public void Login(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String ticket = request.getParameter("ticket");
        uipLog.info("login", "获取到的ticket:", ticket);
        if (StringUtils.isEmpty(ticket)) {
            response.sendRedirect(oaUrl);
            return;
        }
        String logid = "";
        CloseableHttpClient httpClient = HttpClientBuilder.create().build();
        //创建 Get 请求
        HttpGet httpGet = new HttpGet(oaUrl + "/seeyon/thirdpartyController.do?ticket=" + ticket);
        //响应
        CloseableHttpResponse resp = null;
        try {
            //添加请求配置，设置响应时间等
            RequestConfig requestConfig = RequestConfig.custom()
                    .setSocketTimeout(2000) //服务器响应超时时间
                    .setConnectionRequestTimeout(2000) //连接服务器超时时间
                    .build();

            //将配置信息添加到 httpGet 中
            httpGet.setConfig(requestConfig);

            //连接，获取网页
            resp = httpClient.execute(httpGet);
            logid = resp.getFirstHeader("LoginName").getValue();
            uipLog.info("login", "获取到的logid1:", logid);

            Header[] allHeaders = resp.getAllHeaders();
            for (int i = 0; i < allHeaders.length; i++) {
                String name = allHeaders[i].getName();
                String value = allHeaders[i].getValue();
                uipLog.info("login", "获取到的请求头信息:", name + ":" + value);
                if ("LoginName".equals(name)) {
                    logid = value;
                    uipLog.info("login", "获取到的请求头信息:", "找到请求头");
                }
            }


        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            //资源释放
            if (httpGet != null) {
                try {
                    httpGet.clone();
                } catch (CloneNotSupportedException e) {
                    e.printStackTrace();
                }
            }
            if (httpClient != null) {
                try {
                    httpClient.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }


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
//            String url = i8Url + "/Sup/NG3WebLogin/SignLogin?logid=" + logid + "&pwd=" + userPwdStr + "&database=" + databaseName + "&orgid=&openUrl=&urlTitle=&openAlone=" + false;
            String loginfo = "logid=" + logid + "$@$pwd=" + userPwdStr + "$@$database=" + databaseName.replace("NG", "") + "$@$orgid=" + "$@$openUrl=" + "$@$urlTitle=" + "$@$openAlone=false";
            String url = i8Url + "/sup/NG3WebLogin/SSOLogin?loginfo=" + URLDecoder.decode(useWebservice(loginfo)).replace("$urlcompress$", "");
            response.sendRedirect(url);
        }
    }

    @RequestMapping("/logini6p")
    public void Logini6p(HttpServletRequest request, HttpServletResponse response) throws IOException {

        try {
            String logid = request.getParameter("logid");
            QueryWrapper<Secuser> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("logid", logid);
            Secuser fg3User = secuserMapper.selectOne(queryWrapper);

            if (fg3User == null) {
                response.setContentType("text/html;charset=utf-8");
                PrintWriter out = response.getWriter();
                out.println("用户不存在");
                return;
            } else {
                String ocode = fg3User.getLastloginorg();
                String pwd = fg3User.getPwd();
                String loginfo = "dbserver=$@$accout=0001$@$ocode=" + ocode + "$@$logid=" + logid + "$@$pwd=$@$language=zh-cn$@$hidmainform=0$@$funtionurl=$@$epwd=" + pwd;

                JSONObject ssoJO = new JSONObject();
                ssoJO.put("ssoUrl", i6pUrl);
                ssoJO.put("LogInInfo", loginfo);
                ssoJO.put("DeptInfo", i6pEsn);
                ssoJO.put("Production", "i6P");
                String ssoStr = ssoJO.toJSONString();
                String base64 = Base64.getEncoder().encodeToString(ssoStr.getBytes());
                String redirectUrl = "NGIE://" + base64;
                response.sendRedirect(redirectUrl);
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
}
