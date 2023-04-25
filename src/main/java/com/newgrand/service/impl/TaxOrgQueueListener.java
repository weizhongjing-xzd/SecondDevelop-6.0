package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.Itm3InvoBillMapper;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Author: zhanglixin
 * @Data: 2023/4/25 15:31
 * @Description: TODO
 */
@Component
@RabbitListener(queues = "OA_WX_create")//监听的队列名称
public class TaxOrgQueueListener {

    @Autowired
    private Itm3InvoBillMapper itm3InvoBillMapper;

    @Autowired
    private UipLog uipLog;

    @RabbitHandler
    public void process(String message) {
        try {
            uipLog.info("account_book_inspur","记账提交状态回填接收",message);
            //{"invoices":[{"invoiceNum":"03838417","invoiceCode":"4100214130"}],"recordBook":"1"}
            JSONObject rtnJO = JSONObject.parseObject(message);

        }catch (Exception ex){
            uipLog.error("MQ","记账提交状态回填异常",ex.getMessage());
        }
    }
}
