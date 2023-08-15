package com.newgrand.controller;

import com.newgrand.model.I8ReturnModel;
import com.newgrand.service.impl.Fc3ReceiptNoticeService;
import com.newgrand.service.impl.PaybillService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/9 17:18
 * @Description: TODO
 */
@Slf4j
@Api(tags = "付款单接收接口")
@RestController
@RequestMapping("/paybill")
public class PaybillController {

    @Autowired
    private PaybillService paybillService;

    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public @ResponseBody
    I8ReturnModel save(@RequestBody String jsonStr) throws Exception {
        return paybillService.save(jsonStr);
    }

    @RequestMapping(value = "/check", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel check(String phid) throws Exception {
        return paybillService.check(phid);
    }

    @RequestMapping(value = "/uncheck", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel uncheck(String phid) throws Exception {
        return paybillService.uncheck(phid);
    }
}
