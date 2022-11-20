package com.newgrand.controller;

import com.alibaba.fastjson.JSONObject;
import com.newgrand.domain.model.ChangeOrderModel;
import com.newgrand.domain.model.PurchaseOrderModel;
import com.newgrand.service.IPurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Zjky/")
public class PurchaseOrderController {

    @Autowired
    private IPurchaseOrderService purchaseOrderService;

    @PostMapping("test")
    public String test(){
        return "123";
    }

    /**
     * 采购订单-新增
     * @param orderModel
     * @return
     */
    @PostMapping("orderm")
    public JSONObject orderm(@RequestBody PurchaseOrderModel orderModel){
        JSONObject result = new JSONObject();
        if (purchaseOrderService.save(orderModel)){
            result.put("success","success");
            result.put("message","接口同步正常");
        }else {
            result.put("success","error");
            result.put("message","接口同步异常");
        }
        return result;
    }


    /**
     * 采购订单-明细状态变更
     * @param orderModel
     * @return
     */
    @PostMapping("cntpaym")
    public JSONObject cntpaym(@RequestBody ChangeOrderModel orderModel){
        JSONObject result = new JSONObject();
        if (purchaseOrderService.cntpaym(orderModel) > 0){
            result.put("success","success");
            result.put("message","接口同步正常");
        }else {
            result.put("success","error");
            result.put("message","接口同步异常");
        }
        return result;
    }


}
