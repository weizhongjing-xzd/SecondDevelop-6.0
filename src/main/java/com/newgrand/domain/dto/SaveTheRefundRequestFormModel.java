package com.newgrand.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class SaveTheRefundRequestFormModel {
    @NotBlank(message = "合同收款编号不能为空")
    @JsonProperty("name")
    private String name;

    @NotBlank(message = "合同名称不能为空")
    @JsonProperty("CntTitle")
    private String CntTitle;

    @NotBlank(message = "项目编号不能为空")
    @JsonProperty("phidPc")
    private String phidPc;

    @NotBlank(message = "收款单位不能为空")
    @JsonProperty("PhidSenComp")
    private String PhidSenComp;

    @NotBlank(message = "付款单位不能为空")
    @JsonProperty("field_372v0__c")
    private String field_372v0__c;

    @NotBlank(message = "单据日期不能为空")
    @JsonProperty("field_PaymentDate__c")
    private String field_PaymentDate__c;

    @NotBlank(message = "签约公司不能为空")
    @JsonProperty("field_54mt6__c")
    private String field_54mt6__c;

    @NotBlank(message = "结算应收金额不能为空")
    @JsonProperty("field_4vfhN__c")
    private String field_4vfhN__c;

    /*@NotBlank(message = "本期申请收款不能为空")
    @JsonProperty("PayApplyAmtVatFc")
    private String PayApplyAmtVatFc;

    @NotBlank(message = "本期审批金不能为空")
    @JsonProperty("AppAmtVatFc")
    private String AppAmtVatFc;

    @NotBlank(message = "本期实际收款不能为空")
    @JsonProperty("ActAmtVatFc")
    private String ActAmtVatFc;*/

    @NotBlank(message = "付款性质不能为空")
    @JsonProperty("Paytype")
    private String Paytype;

    //预收款
    @NotBlank(message = "合同收款编号不能为空")
    @JsonProperty("field_Cjkf5__c")
    private String field_Cjkf5__c;

    @NotBlank(message = "付款性质不能为空")
    @JsonProperty("field_Advancepaymentamountinlocal__c")
    private String field_Advancepaymentamountinlocal__c;

    @NotBlank(message = "销售订单不能为空")
    @JsonProperty("field_9tGj3__c")
    private String field_9tGj3__c;


    @JsonProperty("SaveTheRefundRequestFormChangeDetails")
    private List<SaveTheRefundRequestFormModel.TheRefundRequestFormChangeDetailList> SaveTheRefundRequestFormChangeDetails;

    @Data
    public static class TheRefundRequestFormChangeDetailList {
        @NotBlank(message = "类型不能为空")
        @JsonProperty("Type")
        public String Type;

        @NotBlank(message = "方向不能为空")
        @JsonProperty("Posotion")
        public String Posotion;

        @NotBlank(message = "款项类别不能为空")
        @JsonProperty("field_CategoryOfPayment__c")
        public String field_CategoryOfPayment__c;

        @NotBlank(message = "款项属性不能为空")
        @JsonProperty("PayPropty")
        public String PayPropty;

        @NotBlank(message = "本次核销金额不能为空")
        @JsonProperty("field_1tx1B__c")
        public String field_1tx1B__c;

        @NotBlank(message = "发票id不能为空")
        @JsonProperty("field_InvoiceNumber__c")
        public String field_InvoiceNumber__c;



    }
}
