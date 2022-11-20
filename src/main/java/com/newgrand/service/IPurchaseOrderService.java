package com.newgrand.service;

import com.newgrand.domain.model.ChangeOrderModel;
import com.newgrand.domain.model.PurchaseOrderModel;

public interface IPurchaseOrderService {

    public boolean save(PurchaseOrderModel orderModel);

    int cntpaym(ChangeOrderModel orderModel);
}
