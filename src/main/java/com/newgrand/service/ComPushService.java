package com.newgrand.service;

import com.newgrand.domain.model.I8ReturnModel;

public interface ComPushService {

    I8ReturnModel push(String sign, String phid);
}
