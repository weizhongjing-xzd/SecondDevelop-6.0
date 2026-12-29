package com.newgrand.service;

import com.newgrand.domain.model.I8ReturnModel;

/**
 * 从交工拉取人员基本信息并保存 i8（第一期）
 */
public interface JgWiseHrEmpSyncService {

    /**
     * 从 pageNumber=0 开始分页拉取，每页 pageSize 条，逐人保存 i8
     */
    I8ReturnModel syncPersonBasicInfoFromJg();
}