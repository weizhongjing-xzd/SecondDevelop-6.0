package com.newgrand.service.impl;

import com.newgrand.domain.dto.SalesContractModel;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.ContractService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {


    @Override
    public I8ReturnModel saveSalesContract(SalesContractModel data) {
        return null;
    }
}
