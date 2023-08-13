package com.newgrand.controller;

import com.newgrand.model.I8ReturnModel;
import com.newgrand.service.impl.Fc3RecTakeService;
import com.newgrand.service.impl.ProjectService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/12 14:21
 * @Description: TODO
 */
@Slf4j
@Api(tags = "收款认领推送保融接口")
@RestController
@RequestMapping("/fc3RecTake")
public class Fc3RecTakeController {
    @Autowired
    private Fc3RecTakeService fc3RecTakeService;


    @RequestMapping(value = "/syncMBS", method = RequestMethod.GET)
    public I8ReturnModel syncMBS(String phid) throws Exception {
        return fc3RecTakeService.syncMBS(phid);
    }
}
