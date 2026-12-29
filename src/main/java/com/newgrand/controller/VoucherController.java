package com.newgrand.controller;

import com.alibaba.fastjson.JSONObject;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.AttachmentService;
import com.newgrand.service.VoucherService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author: zhanglixin
 * @Data: 2022/12/6 13:35
 * @Description: TODO
 */
@Slf4j
@Api(tags = "测试接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/Voucher")
public class VoucherController {

    @Resource
    private AttachmentService attachmentService;
    @Resource
    private VoucherService voucherService;

    @RequestMapping("/test")
    public String test() throws IOException {
        log.info("success!");
        return "success";
    }

    @PostMapping("/voucherPush")
    public I8ReturnModel pushVoucher(@RequestBody JSONObject data) throws Exception {
        String phids = data.getString("phids");
        return voucherService.VoucherPush(phids);
    }

    @PostMapping("/deleteVoucherTemp")
    public I8ReturnModel deleteVoucherTemp() throws Exception {
        return voucherService.deleteVoucherTemp();
    }

}
