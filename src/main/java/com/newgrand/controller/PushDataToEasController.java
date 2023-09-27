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

    /**
     * i8 送审业务单据  调用金蝶新增接口
     * 如果送审之后 流程终止 修改业务单据重新送审  那需要先调用金蝶反审核并删除单据接口  再调用新增接口
     * @param jkdm
     * @param phid
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/push/{jkdm}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel PushData(@PathVariable("jkdm") String jkdm, String phid) throws Exception {
        return pushDataEASService.push(jkdm,phid);
    }

    @RequestMapping(value = "/queryBudget/{jkdm}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel queryBudget(@PathVariable("jkdm") String jkdm, String phid) throws Exception {
        return pushDataEASService.queryBudget(jkdm,phid);
    }

    /**
     * i8审核单据调用金蝶审核接口
     * @param tabname
     * @param phid
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/check/{tabname}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel Check(@PathVariable("tabname") String tabname, String phid) throws Exception {
        return pushDataEASService.check(tabname,phid);
    }

    /**
     * i8取消审核调用金蝶反审核并删除接口
     * i8删除单据 调用金蝶反审核并删除接口
     * @param tabname
     * @param phid
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/uncheck/{tabname}", method = RequestMethod.GET)
    public @ResponseBody
    I8ReturnModel UnCheck(@PathVariable("tabname") String tabname, String phid) throws Exception {
        return pushDataEASService.uncheck(tabname,phid);
    }
}
