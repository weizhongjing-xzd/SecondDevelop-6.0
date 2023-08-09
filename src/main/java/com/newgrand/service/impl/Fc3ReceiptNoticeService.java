package com.newgrand.service.impl;

import com.newgrand.mapper.Fg3EnterpriseMapper;
import com.newgrand.mapper.FgOrglistMapper;
import com.newgrand.mapper.FgOrgrelatitemMapper;
import com.newgrand.model.I8ReturnModel;
import com.newgrand.model.StatusMessage;
import com.newgrand.utils.i8util.EntityConverter;
import com.newgrand.utils.i8util.I8Request;
import com.newgrand.utils.i8util.I8ResultUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/9 17:19
 * @Description: TODO
 */
@Service
public class Fc3ReceiptNoticeService {
    @Autowired
    private I8Request i8Request;

    @Autowired
    private EntityConverter entityConverter;


    @Autowired
    private UipLog uipLog;

    @Autowired
    private FgOrglistMapper fgOrglistMapper;


    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    public I8ReturnModel save(String data) {
        try {
            uipLog.info("fc3ReceiptNotice", "接收到的数据", data);

        }catch (Exception ex){

        }
        return I8ResultUtil.success();
    }
}
