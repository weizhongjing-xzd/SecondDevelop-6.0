package com.newgrand.controller;

import com.newgrand.model.I8ReturnModel;
import com.newgrand.service.impl.QueryNccService;
import com.newgrand.utils.i8util.I8ResultUtil;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "查询数据接口")
@RestController
@RequestMapping("/queryData")
@Slf4j
public class QueryNccController {

    @Autowired
    private QueryNccService queryNccService;

    @RequestMapping(value = "/query/{jkdm}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel queryData(@PathVariable("jkdm") String jkdm, String ncbillno, String nccpkorg) throws Exception {
        return queryNccService.query(jkdm,ncbillno,nccpkorg);
    }

    @GetMapping("/queryall")
    I8ReturnModel queryAllData() {
        return queryNccService.queryAll();
    }

}
