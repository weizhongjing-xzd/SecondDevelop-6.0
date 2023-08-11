package com.newgrand.controller;

import com.newgrand.service.NccVoucherService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/17 10:54
 * @Description: 推送凭证接口
 */
@Api(tags = "推送凭证数据接口")
@RestController
@RequestMapping("/Voucher")
@Slf4j
public class VoucherController {


    @Autowired
    private NccVoucherService nccVoucherService;

    /**
     * 记账中心 记账 凭证保存时触发调用二开接口
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(value = "VoucherAdd", method = RequestMethod.GET,produces = "application/json;charset=utf-8")
    public @ResponseBody
    void VoucherAdd(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        //voucherId:001458,type:01,uyear:2022,date1:2022/08/31,baseCode:0003,org:F2000,loginId:007983
        String voucherId = request.getParameter("voucherId");//凭证号
        String type = request.getParameter("type");//凭证类型
        String uyear = request.getParameter("uyear");//凭证年度
        String date1 = request.getParameter("date1");//记账日期
        String baseCode = request.getParameter("baseCode");//账套
        String org = request.getParameter("org");//记账组织
        String loginId = request.getParameter("loginId");//制单人
        SimpleDateFormat sdf= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String nowTime = sdf.format(new Date());
        String rtnMsg = nccVoucherService.VoucherAdd(voucherId, type, uyear, date1, baseCode, org, loginId);//"N:i8调用二开接口时间:"+nowTime+".";//
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write(rtnMsg);
    }

    /**
     * 记账中心 删除凭证时触发调用二开接口
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(value = "VoucherDel", method = RequestMethod.GET,produces = "application/json;charset=utf-8")
    public @ResponseBody
    void VoucherDel(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        String voucherId = request.getParameter("voucherId");//凭证号
        String type = request.getParameter("type");//凭证类型
        String uyear = request.getParameter("uyear");//凭证年度
        String date1 = request.getParameter("date1");//记账日期
        String baseCode = request.getParameter("baseCode");//账套
        String org = request.getParameter("org");//记账组织
        String loginId = request.getParameter("loginId");//制单人

        String rtnMsg = nccVoucherService.VoucherDel(voucherId, type, uyear, date1, baseCode, org, loginId);
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write(rtnMsg);
    }
}
