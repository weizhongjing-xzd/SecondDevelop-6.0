package com.newgrand.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newgrand.domain.dto.ContractCorrespondModel;
import com.newgrand.domain.dto.SalesContractChangeModel;
import com.newgrand.domain.dto.SalesContractModel;
import com.newgrand.domain.dto.SaveTheRefundRequestFormModel;
import com.newgrand.domain.model.Fg3Enterprise;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.po.Pcm3CntM;
import com.newgrand.service.ContractService;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.i8util.I8Converter;
import com.newgrand.utils.i8util.I8ResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Slf4j
@Api(tags = "合同相关接口")
@RestController
@RequestMapping("/contract")
@RequiredArgsConstructor
public class ContractController {

    @Resource
    UipLog uipLog;

    @Resource
    ContractService contractService;

    @ApiOperation(value = "销售合同信息")
    @PostMapping(value = "/saveSalesContract")
    public I8ReturnModel saveSalesContract(@RequestBody SalesContractModel data) {
        return contractService.saveSalesContract(data);
    }

    @ApiOperation(value = "销售合同变更")
    @PostMapping(value = "/changeSalesContract")
    public I8ReturnModel changeSalesContract(@RequestBody SalesContractChangeModel data) {
        return contractService.changeSalesContract(data);
    }

    @ApiOperation(value = "保存合同对应清单")
    @PostMapping(value = "/saveContractCorrespond")
    public I8ReturnModel saveContractCorrespond(@RequestBody ContractCorrespondModel data) {
        return contractService.saveContractCorrespond(data);
    }

    @ApiOperation(value = "推送接口")
    @PostMapping(value = "/pushToCRM")
    public I8ReturnModel pushToCRM(@RequestBody JSONObject data) {
        return contractService.pushToCRM(data);
    }

    @ApiOperation(value = "销售合同收款")//-认/退款申请单
    @PostMapping(value = "/SaveTheRefundRequestForm")
    public I8ReturnModel SaveTheRefundRequestForm(@RequestBody SaveTheRefundRequestFormModel data) {
        return contractService.savTheRefundRequest(data);
    }

    @ApiOperation(value = "销售合同预收款")//-认/退款申请单
    @PostMapping(value = "/SaveYskheRefundRequestForm")
    public I8ReturnModel savYskTheRefundRequest(@RequestBody SaveTheRefundRequestFormModel data) {
        return contractService.savYskTheRefundRequest(data);
    }




}
