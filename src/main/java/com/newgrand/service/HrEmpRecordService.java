package com.newgrand.service;

import com.newgrand.domain.dto.HrEmpReceiveRequest;
import com.newgrand.domain.model.I8ReturnModel;

public interface HrEmpRecordService {

    /**
     * 接收外部员工数据，组装 saveEmpRecord 请求并保存至 i8
     */
    I8ReturnModel saveEmpFromExternal(HrEmpReceiveRequest request);
}