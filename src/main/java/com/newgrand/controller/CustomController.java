package com.newgrand.controller;

import com.newgrand.service.impl.CustomService;
import com.newgrand.service.impl.SupplyService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: zhanglixin
 * @Data: 2022/11/19 12:41
 * @Description: TODO
 */
@Slf4j
@Api(tags = "手工同步用")
@RestController
@RequestMapping("/custom")
public class CustomController {
    @Autowired
    private CustomService customService;

    @RequestMapping(value = "/syncEas", method = RequestMethod.GET)
    public Object syncEas(String phid) throws Exception {
        return customService.syncEas(phid);
    }
}
