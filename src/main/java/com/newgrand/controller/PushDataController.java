package com.newgrand.controller;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.service.impl.PushDataService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * @Author: zhanglixin
 * @Data: 2024/4/15 19:20
 * @Description: TODO
 */
@Api(tags = "推送数据接口")
@RestController
@RequestMapping("/pushData")
@Slf4j
public class PushDataController {

    @Autowired
    private PushDataService pushDataService;

    /**
     * 推送数据接口
     * @param jkdm
     * @param phid
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/push/{jkdm}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel PushData(@PathVariable("jkdm") String jkdm, String phid) throws Exception {
        return pushDataService.push(jkdm,phid);
    }


}

