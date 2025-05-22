package com.newgrand.domain.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class SalesContractChangeModel {

    @NotBlank(message = "合同变更编号不能为空")
    @JsonProperty("billNo")
    private String billNo;

    @NotBlank(message = "变更前合同编号不能为空")
    @JsonProperty("cntBillNo")
    private String cntBillNo;

    @NotBlank(message = "合同变更标题不能为空")
    @JsonProperty("billName")
    private String billName;

    @NotBlank(message = "项目编号不能为空")
    @JsonProperty("phidPc")
    private String phidPc;

    @NotBlank(message = "变更类型不能为空")
    @JsonProperty("userBglx")
    private String userBglx;

    @NotBlank(message = "甲方单位不能为空")
    @JsonProperty("recCompName")
    private String recCompName;

    @NotBlank(message = "业务版块不能为空")
    @JsonProperty("userCrmYwbk")
    private String userCrmYwbk;

    @NotBlank(message = "合同类型不能为空")
    @JsonProperty("cntType")
    private String cntType;

    @JsonProperty("salesContractChangeDetails")
    private List<ChangeDetailList> salesContractChangeDetails;

    @Data
    public static class ChangeDetailList {
        @NotBlank(message = "合同变更编号不能为空")
        @JsonProperty("billNo")
        public String billNo;

        @NotBlank(message = "项目编号不能为空")
        @JsonProperty("phidPc")
        public String phidPc;

        @NotBlank(message = "变更后清单名称不能为空")
        @JsonProperty("itemName")
        public String itemName;

        @NotBlank(message = "变更后数量不能为空")
        @JsonProperty("qtyNew")
        public String qtyNew;

        @NotBlank(message = "变更后含税单价不能为空")
        @JsonProperty("prcNewVatFc")
        public String prcNewVatFc;

        @NotBlank(message = "变更后价税合计不能为空")
        @JsonProperty("userChgAmtVatFc")
        public String userChgAmtVatFc;
    }
}
