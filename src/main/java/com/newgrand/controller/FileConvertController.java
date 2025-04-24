package com.newgrand.controller;


import com.newgrand.service.impl.FileConvertService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Slf4j
@Api(tags = "文件从base64binary转换成文件")
@RestController
@RequestMapping("/fileCon")
public class FileConvertController {

    @Autowired
    private FileConvertService fileConvertService;

    @ApiOperation(value = "文件转换接口", notes = "文件转换接口", produces = "application/json")
    @RequestMapping(value = "/file", method = RequestMethod.POST)
    void query(String table,String asr_code) {
        fileConvertService.convert(table, asr_code);
    }
}
