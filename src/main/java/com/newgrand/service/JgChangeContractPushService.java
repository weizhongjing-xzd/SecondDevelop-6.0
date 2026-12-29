package com.newgrand.service;

import com.newgrand.domain.model.I8ReturnModel;

/**
 * 1.6 变更合同推送（推交工）
 */
public interface JgChangeContractPushService {

    /**
     * @param changePhid pcm3_cnt_change_m.phid
     */
    I8ReturnModel pushToJg(String changePhid);
}