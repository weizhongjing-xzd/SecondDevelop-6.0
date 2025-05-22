package com.newgrand.domain.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
public class SalesContractModel {

    @NotBlank(message = "单据编码不能为空")
    @JsonProperty("billNo")
    public String billNo;

    @NotBlank(message = "项目编号不能为空")
    @JsonProperty("pcNo")
    public String pcNo;

    @NotBlank(message = "是否含安装不能为空")
    @JsonProperty("userCrmSfhaz")
    public String userCrmSfhaz	;

    @NotBlank(message = "签订日期不能为空")
    @JsonProperty("signDt")
    public String signDt;

    @NotBlank(message = "甲方单位不能为空")
    @JsonProperty("phidReccomp")
    public String phidReccomp;

    @NotBlank(message = "业务版块不能为空")
    @JsonProperty("userCrmYwbk")
    public String userCrmYwbk;

    @NotBlank(message = "合同类型不能为空")
    @JsonProperty("cntType")
    public String cntType;

    @Data
    public static class DetailList {
        @NotBlank(message = "合同编号不能为空")
        @JsonProperty("billNo")
        public String billNo;

        @NotBlank(message = "清单编号不能为空")
        @JsonProperty("itemNo")
        public String itemNo;

        @NotBlank(message = "清单名称不能为空")
        @JsonProperty("itemName")
        public String itemName;

        @NotBlank(message = "数量不能为空")
        @JsonProperty("qty")
        public String qty;

        @NotBlank(message = "含税单价不能为空")
        @JsonProperty("prcVatFc")
        public String prcVatFc;

        @NotBlank(message = "价税合计不能为空")
        @JsonProperty("amtVatFc")
        public String amtVatFc;

        @NotBlank(message = "税率不能为空")
        @JsonProperty("taxrate")
        public String taxrate;
    }
}
