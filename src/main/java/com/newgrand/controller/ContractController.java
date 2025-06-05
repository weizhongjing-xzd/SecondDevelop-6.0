package com.newgrand.controller;

import com.alibaba.fastjson.JSONObject;
import com.newgrand.domain.dto.ContractCorrespondModel;
import com.newgrand.domain.dto.SalesContractChangeModel;
import com.newgrand.domain.dto.SalesContractModel;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.ContractService;
import com.newgrand.service.impl.UipLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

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


}
