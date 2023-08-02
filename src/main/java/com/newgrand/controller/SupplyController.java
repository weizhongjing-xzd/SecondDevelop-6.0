package com.newgrand.controller;

import com.newgrand.service.impl.SupplyService;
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
@RequestMapping("/supply")
public class SupplyController {
    @Autowired
    private SupplyService supplyService;
    @RequestMapping(value = "/syncSupply", method = RequestMethod.GET)
    public @ResponseBody
    Object SyncSupply() throws Exception {
        try{
            supplyService.SyncData();
            return null;
        }catch (Exception ex){
        }
        return null;
    }

    @RequestMapping(value = "/syncEas", method = RequestMethod.GET)
    public Object syncEas(String phid) throws Exception {
        return supplyService.syncEas(phid);
    }
}
