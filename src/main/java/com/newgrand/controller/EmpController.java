package com.newgrand.controller;

import com.newgrand.service.impl.EmpService;
import com.newgrand.service.impl.OrgService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: zhanglixin
 * @Data: 2022/11/19 12:41
 * @Description: TODO
 */
@Slf4j
@Api(tags = "手工同步用")
@RestController
@RequestMapping("/emp")
public class EmpController {
    @Autowired
    private EmpService empService;
    @RequestMapping(value = "/syncEmp", method = RequestMethod.GET)
    public @ResponseBody
    Object SyncEmp(String modified) throws Exception {
        try{
            empService.SyncData(modified);
            return null;
        }catch (Exception ex){
        }
        return null;
    }
    @RequestMapping(value = "/syncEmpStation", method = RequestMethod.GET)
    public @ResponseBody
    Object SyncEmpStation(String modified) throws Exception {
        try{
            empService.SyncStation(modified);
            return null;
        }catch (Exception ex){
        }
        return null;
    }
}
