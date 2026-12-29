package com.newgrand.service;

import com.newgrand.domain.model.I8ReturnModel;

/**
 * 交工人员拉取后直插 i8 库（接口三映射表）
 */
public interface JgWiseHrEmpDbSyncService {

    /**
     * 分页拉取交工人员列表，按身份证查重后新增或更新 i8 库。
     */
    I8ReturnModel syncFromJgToDatabase();
}