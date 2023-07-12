package com.newgrand.controller;

import com.newgrand.service.impl.OrgService;
import com.newgrand.service.impl.StationService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: zhanglixin
 * @Data: 2022/11/18 17:20
 * @Description: TODO
 */
@Slf4j
@Api(tags = "手工同步用")
@RestController
@RequestMapping("/station")
public class StationController {

    @Autowired
    private StationService stationService;
    @RequestMapping(value = "/syncStation", method = RequestMethod.GET)
    public @ResponseBody
    Object SyncStation(String modified) throws Exception {
        try{
            stationService.SyncData(modified);
            return null;
        }catch (Exception ex){
        }
        return null;
    }

}
