package com.newgrand.service.impl;

import com.newgrand.mapper.Fg3EnterpriseMapper;
import com.newgrand.mapper.FgOrglistMapper;
import com.newgrand.mapper.FgOrgrelatitemMapper;
import com.newgrand.model.StatusMessage;
import com.newgrand.utils.i8util.EntityConverter;
import com.newgrand.utils.i8util.I8Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: zhanglixin
 * @Data: 2023/5/8 13:47
 * @Description: TODO
 */
@Service
public class CntMService {
    @Autowired
    private I8Request i8Request;

    @Autowired
    private EntityConverter entityConverter;


    @Autowired
    private UipLog uipLog;

    @Autowired
    private FgOrglistMapper fgOrglistMapper;

    @Autowired
    private FgOrgrelatitemMapper fgOrgrelatitemMapper;

    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    public StatusMessage save(String data) {
        StatusMessage statusMessage = new StatusMessage();
        try {


        }catch (Exception ex){

        }
        return statusMessage;
    }
}
