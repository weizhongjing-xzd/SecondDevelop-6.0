package com.newgrand.controller;

import com.newgrand.domain.dto.HrEmpReceiveRequest;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.HrEmpRecordService;
import com.newgrand.service.JgWiseHrEmpSyncService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@Api(tags = "员工信息接收", description = "外部推送或从交工 Wise-HR 拉取员工数据，二开服务调用 i8 saveEmpRecord 保存。详见 resources/api/员工信息接收接口.md")
@Slf4j
@RestController
@RequestMapping("/HR/Emp")
@RequiredArgsConstructor
@Validated
public class HrEmpController {

    private final HrEmpRecordService hrEmpRecordService;
    private final JgWiseHrEmpSyncService jgWiseHrEmpSyncService;

    @ApiOperation(
            value = "接收外部员工数据并保存至 i8",
            notes = "POST JSON，共 16 个必填字段；路径为 /HR/Emp/receive（含 context-path 时如 /eton/HR/Emp/receive）。"
                    + "i8 登录使用配置文件 i8.user/pwd，外部无需传账号。"
    )
    @ApiResponses({
            @ApiResponse(code = 200, message = "返回 I8ReturnModel，IsOk=true 且 phid 有值表示保存成功"),
            @ApiResponse(code = 400, message = "请求体验证失败（字段为空）"),
            @ApiResponse(code = 500, message = "i8 调用异常或无返回")
    })
    @PostMapping("/receive")
    public I8ReturnModel receive(@Valid @RequestBody HrEmpReceiveRequest request) {
        return hrEmpRecordService.saveEmpFromExternal(request);
    }

    @ApiOperation(
            value = "从交工同步人员至 i8 库",
            notes = "分页 findAllPersonInfo 全量处理；按 credentialsID ↔ hr_epm_main.cardno 查重，存在则更新、不存在则新增。"
    )
    @PostMapping("/syncFromJg")
    public I8ReturnModel syncFromJg() {
        log.info("[API] POST /HR/Emp/syncFromJg 开始");
        I8ReturnModel result = jgWiseHrEmpSyncService.syncPersonBasicInfoFromJg();
        log.info("[API] POST /HR/Emp/syncFromJg 结束 isOk={}, message={}", result.getIsOk(), result.getMessage());
        return result;
    }
}