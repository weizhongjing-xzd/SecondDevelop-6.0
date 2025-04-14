package com.newgrand.controller;

import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.QueryReq;
import com.newgrand.model.ResultBankReq;
import com.newgrand.model.ResultReq;
import com.newgrand.utils.i8util.I8Result;
import com.newgrand.service.HandleCustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

@RestController
@Scope("prototype")
@RequestMapping("/customer")
public class HandleCustomerController {

/*    @Autowired
    private HandleCustomerService handleCustomerService;
    //客商信息推入
    @PostMapping(value = "/push/{jkdm}")
    public I8ReturnModel push(@PathVariable("jkdm")String jkdm, String phid) throws Exception {
        return handleCustomerService.push(jkdm,phid);
    }*/

    @Autowired
    private HandleCustomerService handleCustomerService;

    //客商信息推入
    @PostMapping(value = "/push")
    public I8ReturnModel push(String phid) throws Exception {
        return handleCustomerService.push(phid);
    }

    //客商信息查询
    @PostMapping(value = "/query")
    public I8ReturnModel query(String phid) throws Exception {
        return handleCustomerService.query(phid);
    }

    //客商银行信息推入
    @PostMapping(value = "/pushBank")
    public I8ReturnModel pushBank(String phid) throws Exception {
        return handleCustomerService.pushBank(phid);
    }


}
