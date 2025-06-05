package com.newgrand.service;

import com.alibaba.fastjson.JSONObject;
import com.newgrand.domain.dto.*;
import com.newgrand.domain.model.I8ReturnModel;
import org.springframework.stereotype.Service;

@Service
public interface ContractService {
    I8ReturnModel saveSalesContract(SalesContractModel data);
    I8ReturnModel changeSalesContract(SalesContractChangeModel data);
    I8ReturnModel saveContractCorrespond(ContractCorrespondModel data);
    I8ReturnModel pushToCRM(JSONObject data);

    I8ReturnModel savTheRefundRequest(SaveTheRefundRequestFormModel data);

    I8ReturnModel savYskTheRefundRequest(SaveTheRefundRequestFormModel data);
}