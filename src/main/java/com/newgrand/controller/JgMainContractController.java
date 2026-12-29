package com.newgrand.controller;

import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.JgChangeContractPushService;
import com.newgrand.service.JgMainContractPushService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotBlank;

@Api(tags = "合同推送交工", description = "1.3 主合同、1.6 变更合同推送（推交工），重点项目且 app_status=1")
@Slf4j
@RestController
@RequestMapping("/Contract/Jg")
@RequiredArgsConstructor
@Validated
public class JgMainContractController {

    private final JgMainContractPushService jgMainContractPushService;
    private final JgChangeContractPushService jgChangeContractPushService;

    @ApiOperation(value = "主合同推送交工、交投", notes = "先 CGI 1.3 推交工，成功后再 CGI 1.4 推交投；不满足 app_status=1 或 user_zdxm=8 时不推送")
    @GetMapping("/main/push")
    public I8ReturnModel pushMainContract(
            @ApiParam(value = "pcm3_cnt_m.phid", required = true)
            @RequestParam @NotBlank(message = "单据主键 phid 不能为空") String phid) {
        log.info("[API] GET /Contract/Jg/main/push phid={}", phid);
        I8ReturnModel result = jgMainContractPushService.pushToJg(phid);
        log.info("[API] GET /Contract/Jg/main/push 结束 phid={}, isOk={}, message={}",
                phid, result.getIsOk(), result.getMessage());
        return result;
    }

    @ApiOperation(value = "变更合同推送交工、交投", notes = "先 CGI 1.6 推交工，成功后再 CGI 1.7 推交投；不满足 app_status=1 或 user_zdxm=8 时不推送")
    @GetMapping("/change/push")
    public I8ReturnModel pushChangeContract(
            @ApiParam(value = "pcm3_cnt_change_m.phid", required = true)
            @RequestParam @NotBlank(message = "单据主键 phid 不能为空") String phid) {
        log.info("[API] GET /Contract/Jg/change/push phid={}", phid);
        I8ReturnModel result = jgChangeContractPushService.pushToJg(phid);
        log.info("[API] GET /Contract/Jg/change/push 结束 phid={}, isOk={}, message={}",
                phid, result.getIsOk(), result.getMessage());
        return result;
    }
}