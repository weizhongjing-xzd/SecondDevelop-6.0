package com.newgrand.controller;

import com.newgrand.service.AttachmentService;
import com.newgrand.service.ReceiveService;
import com.newgrand.utils.i8util.I8RequestNew;
import lombok.RequiredArgsConstructor;
import io.swagger.annotations.Api;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.io.IOException;


/**
 * @Author: zhanglixin
 * @Data: 2022/12/6 13:35
 * @Description: TODO
 */
@Slf4j
@Api(tags = "测试接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/Test")
public class TestController {

    final AttachmentService attachmentService;
    final ReceiveService receiveService;
    final I8RequestNew i8RequestNew;

    @Value("${i8.url}")
    private String i8Url;

    @RequestMapping("/syncCustomer")
    public void customer() throws IOException {
        receiveService.getCustomer();
    }

    @RequestMapping("/syncSupply")
    public void supply() throws IOException {
        receiveService.getSupply();
    }

}
