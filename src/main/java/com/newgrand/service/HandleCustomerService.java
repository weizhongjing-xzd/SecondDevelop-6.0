package com.newgrand.service;


import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.QueryReq;
import com.newgrand.model.ResultReq;
import org.springframework.stereotype.Service;

@Service
public interface HandleCustomerService {

    I8ReturnModel push(String phid) throws Exception;

    I8ReturnModel pushAll() throws Exception;

    I8ReturnModel query(String phid) throws Exception;

    I8ReturnModel pushBank(String phid) throws Exception;

    I8ReturnModel pushBankAll() throws Exception;

}
