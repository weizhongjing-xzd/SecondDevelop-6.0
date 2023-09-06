package com.newgrand.controller;

import com.newgrand.model.I8ReturnModel;
import com.newgrand.service.impl.PushDataEASService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/9 21:37
 * @Description: TODO
 */
@Api(tags = "推送NC数据接口")
@RestController
@RequestMapping("/pushDataToEas")
@Slf4j
public class PushDataToEasController {

    @Autowired
    private PushDataEASService pushDataEASService;

    @RequestMapping(value = "/push/{jkdm}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel PushData(@PathVariable("jkdm") String jkdm, String phid) throws Exception {
        return pushDataEASService.push(jkdm,phid);
    }

    @RequestMapping(value = "/check/{tabname}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel Check(@PathVariable("tabname") String tabname, String phid) throws Exception {
        return pushDataEASService.check(tabname,phid);
    }

    @RequestMapping(value = "/uncheck/{tabname}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel UnCheck(@PathVariable("tabname") String tabname, String phid) throws Exception {
        return pushDataEASService.uncheck(tabname,phid);
    }
}
