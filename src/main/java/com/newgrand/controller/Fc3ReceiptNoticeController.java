package com.newgrand.controller;

import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.StatusMessage;
import com.newgrand.service.impl.CntMService;
import com.newgrand.service.impl.Fc3ReceiptNoticeService;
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
@Api(tags = "银行流水接收接口")
@RestController
@RequestMapping("/fc3ReceiptNotice")
public class Fc3ReceiptNoticeController {

    @Autowired
    private Fc3ReceiptNoticeService fc3ReceiptNoticeService;

    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public @ResponseBody
    I8ReturnModel save(@RequestBody String jsonStr) throws Exception {
        return fc3ReceiptNoticeService.save(jsonStr);
    }
}
