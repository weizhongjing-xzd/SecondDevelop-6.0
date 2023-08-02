package com.newgrand.controller;

import com.alibaba.druid.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.PFormSSOConfigMapper;
import com.newgrand.model.CPfcBillnoRuleM;
import com.newgrand.model.Fg3User;
import com.newgrand.mapper.Fg3UserMapper;
import com.newgrand.mapper.UIPCommonMapper;
import com.newgrand.model.PFormSSOConfig;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.security.AESECBPKCS5Padding;
import com.newgrand.utils.security.OaAES;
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
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @Value("${oa.ssoi8Secret}")
    private String oaSSOi8Secret;

    @Autowired
    private Fg3UserMapper fg3UserMapper;

    @Autowired
    private UIPCommonMapper uipCommonMapper;
    @Autowired
    private UipLog uipLog;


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
            /*
            String logid = request.getParameter("loginid");
            String timestamp = request.getParameter("ts");
            String sign = request.getParameter("token");
             */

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

}
