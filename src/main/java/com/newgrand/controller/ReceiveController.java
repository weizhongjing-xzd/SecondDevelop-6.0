package com.newgrand.controller;

import com.newgrand.domain.dto.CustomDTO;
import com.newgrand.domain.dto.PFormSjglModel;
import com.newgrand.domain.dto.ProjectDTO;
import com.newgrand.domain.dto.SalesContractModel;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.ContractService;
import com.newgrand.service.ReceiveService;
import com.newgrand.service.impl.UipLog;
import com.newgrand.utils.CompletableFutureUtil;
import com.newgrand.utils.i8util.I8ResultUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Api(tags = "同步接口")
@RestController
@RequestMapping("/receive")
public class ReceiveController {

    @Autowired
    private UipLog uipLog;
    @Autowired
    private CompletableFutureUtil completableFutureUtil;

    @Resource
    ReceiveService receiveService;


    @ApiOperation(value = "商机管理")
    @PostMapping(value = "/businessOpp")
    public I8ReturnModel saveSjgl(@RequestBody PFormSjglModel data) {
        return receiveService.saveSjgl(data);
    }

    @PostMapping("/CRM/project")
    public @ResponseBody I8ReturnModel project(@RequestBody ProjectDTO projectDTO) {
        try {
            return receiveService.saveProject(projectDTO);
        } catch (Exception ex) {
            uipLog.error("project_table", "接口异常", ex.getMessage());
            return I8ResultUtil.error("接口异常:"+ex.getMessage());
        }
    }

    @PostMapping("/CRM/custom")
    public @ResponseBody I8ReturnModel GetCustom(@RequestBody List<CustomDTO> customList) {
        try {
            completableFutureUtil.supplyAsync(() -> receiveService.getCustom(customList));
            return I8ResultUtil.success("接收客户数据成功");
        } catch (Exception e) {
            uipLog.error("Custom", "调用客户接收接口异常", e.getMessage());
            return I8ResultUtil.error("接口异常:"+e.getMessage());
        }
    }

}
