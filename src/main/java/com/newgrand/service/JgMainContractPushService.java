package com.newgrand.service;

import com.newgrand.domain.model.I8ReturnModel;

/**
 * 1.3 主合同推送（推交工）
 */
public interface JgMainContractPushService {

    /**
     * 按合同主键推送交工 CGI（前置条件 app_status=1 且 user_zdxm=8）
     */
    I8ReturnModel pushToJg(String contractPhid);
}