package com.newgrand.controller;

import com.newgrand.service.impl.ProjectService;
import com.newgrand.service.impl.SupplyService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/2 14:16
 * @Description: TODO
 */
@Slf4j
@Api(tags = "手工同步用")
@RestController
@RequestMapping("/project")
public class ProjectTableController {


    @Autowired
    private ProjectService projectService;


    @RequestMapping(value = "/syncEas", method = RequestMethod.GET)
    public Object syncEas(String phid) throws Exception {
        return projectService.syncEas(phid);
    }
}
