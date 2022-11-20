package com.newgrand.domain.model;

import com.newgrand.domain.dbo.PFormPurchaseOrderDEntity;
import com.newgrand.domain.dbo.PFormPurchaseOrderEntity;
import lombok.Data;
import java.util.List;


@Data
public class PurchaseOrderInsertModel extends PFormPurchaseOrderEntity {
    private List<PFormPurchaseOrderDEntity> details;
}
