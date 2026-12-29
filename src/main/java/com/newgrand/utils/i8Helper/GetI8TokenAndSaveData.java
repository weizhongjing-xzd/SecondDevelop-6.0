package com.newgrand.utils.i8Helper;

import cn.hutool.http.HttpException;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSONArray;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * @author JiaMinquan
 * @version 1.0
 * @description: TODO i8获取token,及数据保存替换
 * @date 2023/11/13 15:51
 */
@Service
public class GetI8TokenAndSaveData {

    //@Value("${i8.ip}")
    @Value("${i8.url}")
    private String i8url;

    @Value("${i8.user}")
    private String i8user;

    @Value("${i8.pwd}")
    private String i8pwd;

    @Value("${i8.sysuser}")
    private String sysuser;

    @Value("${i8.syspwd}")
    private String syspwd;

    @Value("${i8.database}")
    private String databaseName;//"0001"没有NG

    @Value("${i8.ocode}")
    private String ocode;



    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * @description: TODO 调用i8保存接口
     * @author: JiaMinquan
     * @date: 2023/10/19 13:17
     * @param:
     * @param: saveUrl
     * @param: data
     * @return: String
     **/
    public String SavePost(String saveUrl, JSONObject data) {
        String retMsg = "";
        try {
            String bakMsg = HttpRequest.post(saveUrl)
                    .header("accept", "*/*")
                    .header("connection", "Keep-Alive")
                    .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")//一定要注意请求数据格式表单类型的用x-www-form-urlencoded
                    .header("Authorization", getI8Token()) //i8的token
                    //.form("gdt",aa)
                    //.form("ng3_logid", "662220930000001")
                    .form(data)
                    .timeout(3600000)
                    .execute()
                    .body();
            retMsg = bakMsg;
            System.out.println("bakMsg = " + bakMsg);
        } catch (HttpException e) {
            e.printStackTrace();
            System.out.println("程序异常:" + e.getMessage());
        }
        return retMsg;
    }

    /**
     * @description: TODO 调用i8保存接口
     * @author: JiaMinquan
     * @date: 2025/07/04 13:17
     * @param: 请求格式:application/json; charset=UTF-8
     * @param: saveUrl
     * @param: data
     * @return: String
     **/
    public String SavePostByJson(String saveUrl, JSONObject data) {
        String retMsg = "";
        try {
            String bakMsg = HttpRequest.post(saveUrl)
                    .header("accept", "*/*")
                    .header("connection", "Keep-Alive")
                    .header("Content-Type", "application/json; charset=UTF-8")//一定要注意请求数据格式表单类型的用x-www-form-urlencoded
                    .header("Authorization", getI8Token()) //i8的token
                    .body(String.valueOf(data))
                    .timeout(3600000)
                    .execute()
                    .body();
            retMsg = bakMsg;
            System.out.println("bakMsg = " + bakMsg);
        } catch (HttpException e) {
            e.printStackTrace();
            System.out.println("程序异常:" + e.getMessage());
        }
        return retMsg;
    }

    /**
     * @Description: TODO get请求方法
     * @Param: [saveUrl, data]
     * @return: java.lang.String
     * @Author: JiaMinquan
     * @Date: 2024/5/13 20:31
     */
    public String SaveGet(String saveUrl, JSONObject data) {
        String retMsg = "";
        try {
            String bakMsg = HttpRequest.get(saveUrl)
                    .header("accept", "*/*")
                    .header("connection", "Keep-Alive")
                    .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")//一定要注意请求数据格式表单类型的用x-www-form-urlencoded
                    .header("Authorization", getI8Token()) //i8的token
                    //.form("gdt",aa)
                    //.form("ng3_logid", "662220930000001")
                    .form(data)
                    .timeout(30000)
                    .execute()
                    .body();
            retMsg = bakMsg;
            System.out.println("bakMsg = " + bakMsg);
        } catch (HttpException e) {
            e.printStackTrace();
            System.out.println("程序异常:" + e.getMessage());
        }
        return retMsg;
    }

    /**
     * @Description: TODO
     * @Param: [saveUrl, data]
     * @return: java.lang.String
     * @Author: JiaMinquan
     * @Date: 2025/6/26 11:53
     */
    public String ParamGet(String getUrl) {
        String retMsg = "";
        try {
            String bakMsg = HttpRequest.get(getUrl)
                    .header("accept", "*/*")
                    .header("connection", "Keep-Alive")
                    .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")//一定要注意请求数据格式表单类型的用x-www-form-urlencoded
                    .header("Authorization", getI8Token()) //i8的token
                    .timeout(30000)
                    .execute()
                    .body();
            retMsg = bakMsg;
            //System.out.println("bakMsg = " + bakMsg);
        } catch (HttpException e) {
            e.printStackTrace();
            System.out.println("程序异常:" + e.getMessage());
        }
        return retMsg;
    }

    /**
     * @description: TODO 用账号模拟登录来获取i8系统的token权限
     * @author: JiaMinquan
     * @date: 2023/10/19 11:43
     * @param:
     * @return: String
     **/
    public String getI8Token() {
        String surl = i8url + "/api/KernelSessionNew";//i8url + "/api/KernelSessionNew"或i8url + "/api/KernelSession"
        String loginId = i8user;
        String pwd = StringUtils.isEmpty(i8pwd) ? "" : Base64.getEncoder().encodeToString(i8pwd.getBytes(StandardCharsets.UTF_8));
        String ocodes = ocode;

        JSONObject jsb = new JSONObject();
        jsb.put("ucode", databaseName.replace("NG", "").replace("ng", "")); //账套
        jsb.put("loginid", loginId); //账号
        jsb.put("pwd", pwd); //密码
        jsb.put("ocode", ocodes); // 账号所在的组织编号

        String ngToken = "";

        try {
            String rtnMsg = HttpRequest.get(surl) //也可以用http://10.22.13.219:34652/api/KernelSession
                    .header("accept", "*/*")
                    .header("connection", "Keep-Alive")
                    .header("Content-Type", "application/json; charset=UTF-8") //一定要注意请求数据格式表单类型的用x-www-form-urlencoded
                    //.header("Authorization", token) //如果有cookie 或者token进行鉴权,可以在此添加
                    //.form("ucode", "NG0001")
                    //.form("ocode", "20000452")
                    //.form("loginid", "api")
                    //.form("pwd", "api")
                    .form(jsb)
                    .timeout(3000)
                    .execute()
                    .body();
            JSONObject jsonObject = JSONObject.parseObject(rtnMsg);
            //System.out.println("jsonObject = " + jsonObject);
            ngToken = jsonObject.getString("accesstoken");
            System.out.println("accesstoken = " + ngToken);
        } catch (HttpException e) {
            e.printStackTrace();
            System.out.println("程序异常:" + e.getMessage());
        }
        return ngToken;
    }

    /**
    * @Description: TODO 超管账号获取token
    * @Param: []
    * @return: java.lang.String
    * @Author: JiaMinquan
    * @Date: 2025/7/16 19:07
    */
    public String getI8SysToken() {
        String surl = i8url + "/api/KernelSessionNew";//i8url + "/api/KernelSessionNew"或i8url + "/api/KernelSession"
        String loginId = sysuser;
        String pwd = StringUtils.isEmpty(syspwd) ? "" : Base64.getEncoder().encodeToString(syspwd.getBytes(StandardCharsets.UTF_8));
        String ocodes = ocode;

        JSONObject jsb = new JSONObject();
        jsb.put("ucode", databaseName.replace("NG", "").replace("ng", "")); //账套
        jsb.put("loginid", loginId); //账号
        jsb.put("pwd", pwd); //密码
        jsb.put("ocode", ocodes); // 账号所在的组织编号

        String ngToken = "";

        try {
            String rtnMsg = HttpRequest.get(surl) //也可以用http://10.22.13.219:34652/api/KernelSession
                    .header("accept", "*/*")
                    .header("connection", "Keep-Alive")
                    .header("Content-Type", "application/json; charset=UTF-8") //一定要注意请求数据格式表单类型的用x-www-form-urlencoded
                    //.header("Authorization", token) //如果有cookie 或者token进行鉴权,可以在此添加
                    //.form("ucode", "NG0001")
                    //.form("ocode", "20000452")
                    //.form("loginid", "api")
                    //.form("pwd", "api")
                    .form(jsb)
                    .timeout(3000)
                    .execute()
                    .body();
            JSONObject jsonObject = JSONObject.parseObject(rtnMsg);
            System.out.println("jsonObject = " + jsonObject);
            ngToken = jsonObject.getString("accesstoken");
        } catch (HttpException e) {
            e.printStackTrace();
            System.out.println("程序异常:" + e.getMessage());
        }
        return ngToken;
    }

    /**
    * @Description: TODO 超管账号的保存方法
    * @Param: [saveUrl, data]
    * @return: java.lang.String
    * @Author: JiaMinquan
    * @Date: 2025/7/16 19:09
    */
    public String SavePostSysByJson(String saveUrl, JSONObject data) {
        String retMsg = "";
        try {
            String bakMsg = HttpRequest.post(saveUrl)
                    .header("accept", "*/*")
                    .header("connection", "Keep-Alive")
                    .header("Content-Type", "application/json; charset=UTF-8")//一定要注意请求数据格式表单类型的用x-www-form-urlencoded
                    .header("Authorization", getI8SysToken()) //i8的token
                    .body(String.valueOf(data))
                    .timeout(3600000)
                    .execute()
                    .body();
            retMsg = bakMsg;
            System.out.println("bakMsg = " + bakMsg);
        } catch (HttpException e) {
            e.printStackTrace();
            System.out.println("程序异常:" + e.getMessage());
        }
        return retMsg;
    }

    /**
     * @description: TODO 动态用账号模拟登录来获取i8系统的token权限
     * @author: JiaMinquan
     * @date: 2023/10/19 11:43
     * @param:
     * @return: String
     **/
    public String getI8TokenTrends(String userNo, String userPwd) {
        String surl = i8url + "/api/KernelSessionNew";//i8url + "/api/KernelSessionNew"或i8url + "/api/KernelSession"
        String loginId = userNo;
        String pwd = StringUtils.isEmpty(userPwd) ? "" : Base64.getEncoder().encodeToString(userPwd.getBytes(StandardCharsets.UTF_8));
        String ocodes = ocode;

        JSONObject jsb = new JSONObject();
        jsb.put("ucode", databaseName.replace("NG", "").replace("ng", "")); //账套
        jsb.put("loginid", loginId); //账号
        jsb.put("pwd", pwd); //密码
        jsb.put("ocode", ocodes); // 账号所在的组织编号

        String ngToken = "";

        try {
            String rtnMsg = HttpRequest.get(surl) //也可以用http://10.22.13.219:34652/api/KernelSession
                    .header("accept", "*/*")
                    .header("connection", "Keep-Alive")
                    .header("Content-Type", "application/json; charset=UTF-8") //一定要注意请求数据格式表单类型的用x-www-form-urlencoded
                    //.header("Authorization", token) //如果有cookie 或者token进行鉴权,可以在此添加
                    //.form("ucode", "NG0001")
                    //.form("ocode", "20000452")
                    //.form("loginid", "api")
                    //.form("pwd", "api")
                    .form(jsb)
                    .timeout(3000)
                    .execute()
                    .body();
            JSONObject jsonObject = JSONObject.parseObject(rtnMsg);
            System.out.println("jsonObject = " + jsonObject);
            ngToken = jsonObject.getString("accesstoken");
        } catch (HttpException e) {
            e.printStackTrace();
            System.out.println("程序异常:" + e.getMessage());
        }
        return ngToken;
    }

    //HttpRequest get = HttpUtil.createGet(url);
    //// 如果有cookie 或者token进行鉴权，可以在此添加
    ////get.header("cookie",cookie);
    //String body = get.execute().body();
    //System.out.println("body = " + body);

    public String SetMstFormData(String baseData, JSONObject jsb) {
        JSONObject root = JSON.parseObject(baseData);
        try {
            JSONObject form = root.getJSONObject("form").getJSONObject("newRow");
            if (form == null) {
                form = root.getJSONObject("form").getJSONObject("modifiedRow");
            }
            if (form.size() >= jsb.size()) {
                for (String key : jsb.keySet()) {
                    form.put(key, jsb.get(key));
                }
            } else {
                throw new Exception("替换数据长度与模板不相等");
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("程序异常:" + exception.getMessage());
        }
        return root.toJSONString();
    }

    /**
     * @Description: TODO 单行表体用
     * @Param: [baseData, jsb]
     * @return: java.lang.String
     * @Author: JiaMinquan
     * @Date: 2023/12/20 21:58
     */
    public String SetTabGridData(String baseData, JSONObject jsb) {
        JSONObject root = JSON.parseObject(baseData);
        try {
            if (root.getJSONObject("table").getJSONArray("newRow").size() > 0) {
                JSONObject form = root.getJSONObject("table").getJSONArray("newRow").getJSONObject(0).getJSONObject("row");
                if (form == null) {
                    form = root.getJSONObject("table").getJSONArray("modifiedRow").getJSONObject(0).getJSONObject("row");
                }
                if (form.size() >= jsb.size()) {
                    for (String key : jsb.keySet()) {
                        form.put(key, jsb.get(key));
                    }
                } else {
                    throw new Exception("替换数据长度与模板不相等");
                }
            } else {
                throw new Exception("模板为空");
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("程序异常:" + exception.getMessage());
        }
        return root.toJSONString();
    }


    /**
     * @Description: TODO 测试demo在下面getNewRowTemplate()和SetTabGridDataMore()方法联合使用
     * TODO ====>此方法适用于单行和多行 先制作需要的表体模板 baseData是原表体模板  gridNum需要新增表体的行数
     * @Param: [baseData, gridNum]
     * @return: java.lang.String
     * @Author: JiaMinquan
     * @Date: 2023/12/21 0:16
     */
    public String GetNewRowTemplate(String baseData, int gridNum) {
        JSONObject root = JSON.parseObject(baseData);
        //新增行数组模板
        JSONArray newRowTemplate = null;
        try {
            newRowTemplate = com.alibaba.fastjson2.JSONObject.parseObject(baseData).getJSONObject("table").getJSONArray("newRow");
            //if (newRowTemplate.size() < 1 || newRowTemplate.isEmpty()) {
            //    return "{\"table\":{\"key\":\"PhId\"}}";
            //}
            //TODO 因为在原来的模板基础上增加的,需要减去1,所以需要增3行数据的话在原有的1行上再加两行就行了
            for (int i = 0; i < gridNum - 1; i++) {
                //新增行模板
                JSONObject row = root.getJSONObject("table").getJSONArray("newRow").getJSONObject(0).getJSONObject("row");
                if (row == null) {
                    row = root.getJSONObject("table").getJSONArray("modifiedRow").getJSONObject(0).getJSONObject("row");
                }
                JSONObject rowData = new JSONObject();
                rowData.put("row", row);
                newRowTemplate.add(rowData);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return "{\"table\":{\"key\":\"PhId\",\"newRow\":" + newRowTemplate + "},\"isChanged\":true}";
    }

    /**
     * @Description: TODO 测试demo在下面getNewRowTemplate()和SetTabGridDataMore()方法联合使用 ====> 制作多行数据模板,并替换数据
     * @Param: [baseData, changeRows, gridNum]
     * @return: java.lang.String
     * @Author: JiaMinquan
     * @Date: 2023/12/21 0:22
     */
    public String SetTabGridDataMore(String baseData, JSONArray changeRows, int gridNum) {
        JSONObject root = JSONObject.parseObject(baseData);
        try {
            for (int i = 0; i < gridNum; i++) {
                if (root.getJSONObject("table").getJSONArray("newRow").size() > 0) {
                    JSONObject row = root.getJSONObject("table").getJSONArray("newRow").getJSONObject(i).getJSONObject("row");
                    if (row == null) {
                        row = root.getJSONObject("table").getJSONArray("modifiedRow").getJSONObject(i).getJSONObject("row");
                    }
                    com.alibaba.fastjson2.JSONObject rowData = changeRows.getJSONObject(i);
                    if (row.size() >= rowData.size()) {
                        for (String key : rowData.keySet()) {
                            row.put(key, rowData.get(key));
                        }
                    } else {
                        throw new Exception("替换数据长度与模板不相等");
                    }
                } else {
                    throw new Exception("模板为空");
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            System.out.println("程序异常:" + exception.getMessage());
        }
        return root.toJSONString();
    }

    //@Test
    //void Test13() throws IOException {
    //
    //    //数据模板
    //    String baseData = "{\"table\":{\"key\":\"PhId\",\"newRow\":[{\"row\":{\"Pphid\":\"\",\"SortId\":-1,\"TakeAmt\":1100,\"TakeAmtFc\":100,\"PhidCon\":\"\",\"PhidConBalanceplan\":\"\",\"PhidOrder\":\"\",\"PhidOrderDtl\":\"\",\"PhidTakeDept\":\"\",\"PhidTakePsn\":\"750231025000002\",\"PhidPc\":\"750231117000018\",\"PhidBusPsn\":\"\",\"Remark\":\"\",\"ImpInfo\":\"\",\"RestTakeAmt\":1100,\"RestTakeAmtFc\":100,\"PhidSourcemid\":\"\",\"PhidSourceid\":\"\",\"ItemResource\":\"\",\"ResourceType\":\"\",\"ResourceBillCode\":\"\",\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"NgInsertDt\":null,\"NgUpdateDt\":null,\"PhId\":\"\",\"NgRecordVer\":0,\"RedFlag\":0,\"PhidBidbondpay\":\"\",\"PhidFundType\":\"\",\"ConNo\":\"\",\"ConName\":\"\",\"ConAmtFc\":0,\"BalanceplanId\":\"\",\"MilestoneName\":\"\",\"OrderNo\":\"\",\"OrderLineNo\":\"\",\"SkuNo\":\"\",\"SkuName\":\"\",\"Spec\":\"\",\"ProjName\":\"测试项目1117(XM1000021)\",\"TakeDeptEXName\":\"\",\"TakeDeptEXNameNew\":\"\",\"BusPsnName\":\"\",\"TakePsnName\":\"贾敏权\",\"BidbondPay\":\"\",\"PhidFundType_EXName\":\"\",\"key\":null}}]},\"isChanged\":true}";
    //    int rows = 1;//表体行数,根据数据的多少判断
    //    //获取新模板
    //    String newRowTemplate = GetNewRowTemplate(baseData, rows);
    //    System.out.println("newRowTemplate = " + newRowTemplate);
    //    //把需要替换的数据封装到数组中
    //    JSONArray changeRows = new JSONArray();
    //    for (int i = 0; i < rows; i++) {
    //        com.alibaba.fastjson2.JSONObject jsb = new com.alibaba.fastjson2.JSONObject();
    //        jsb.put("Pphid", i);
    //        changeRows.add(jsb);
    //    }
    //    //获取到最终需要的数据模板
    //    String s = SetTabGridDataMore(newRowTemplate, changeRows, rows);
    //    System.out.println("s = " + s);
    //
    //}


}
