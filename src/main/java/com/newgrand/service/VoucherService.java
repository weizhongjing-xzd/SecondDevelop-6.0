package com.newgrand.service;

import com.newgrand.domain.model.I8ReturnModel;
import org.springframework.stereotype.Service;

public interface VoucherService {

    public I8ReturnModel VoucherPush(String phids) throws Exception;

    public I8ReturnModel deleteVoucherTemp() throws Exception;

}
