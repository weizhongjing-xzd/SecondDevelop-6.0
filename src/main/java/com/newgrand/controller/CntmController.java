package com.newgrand.controller;

import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.StatusMessage;
import com.newgrand.service.impl.CntMService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: zhanglixin
 * @Data: 2023/5/8 13:44
 * @Description: TODO
 */
@Slf4j
@Api(tags = "合同信息接收接口")
@RestController
@RequestMapping("/Cntm")
public class CntmController {

    @Autowired
    private CntMService cntMService;

    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public @ResponseBody
    StatusMessage save(@RequestBody String jsonStr) throws Exception {
        return cntMService.save(jsonStr);
    }
}
