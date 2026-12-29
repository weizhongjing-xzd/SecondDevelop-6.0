package com.newgrand.controller;

import com.alibaba.fastjson.JSONObject;
import com.newgrand.service.I8cExtendService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Api(tags = "i8c功能扩展接口")
@RestController
@RequestMapping("/Com")
public class ExtendController {

    @Autowired
    I8cExtendService i8cExtendService;

    @ApiOperation("I8功能扩展")
    @GetMapping("/extendFunc")
    @CrossOrigin
    public JSONObject extendFunc(@RequestParam String extendFunName,
                                 @RequestParam String encodeParams) {
        return i8cExtendService.extendFun(extendFunName, encodeParams);
    }
}
