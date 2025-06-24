package com.newgrand.domain.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 合同信息接口参数
 */
@Data
public class SalesContractModel {

    @NotBlank(message = "单据编码不能为空")
    @JsonProperty("billNo")
    private String billNo;

    @NotBlank(message = "单据名称不能为空")
    @JsonProperty("billName")
    private String billName;

    @JsonProperty("pcNo")
    private String pcNo;

    @NotBlank(message = "是否含安装不能为空")
    @JsonProperty("userCrmSfhaz")
    private String userCrmSfhaz	;

    @NotBlank(message = "签订日期不能为空")
    @JsonProperty("signDt")
    private String signDt;

    @NotBlank(message = "甲方单位不能为空")
    @JsonProperty("phidReccomp")
    private String phidReccomp;

    @NotBlank(message = "业务版块不能为空")
    @JsonProperty("userCrmYwbk")
    private String userCrmYwbk;

    @NotBlank(message = "合同类型不能为空")
    @JsonProperty("cntType")
    private String cntType;

    @JsonProperty("salesContractDetails")
    private List<DetailList> salesContractDetails;

    @JsonProperty("recPlanDetails")
    private List<RecPlanList> recPlanDetails;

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

    @Data
    public static class RecPlanList {
        @JsonProperty("userBh")
        public String userBh;

        @JsonProperty("userYjwcsj")
        public String userYjwcsj;

        @JsonProperty("userSktj")
        public String userSktj;

        @JsonProperty("userSkbl")
        public String userSkbl;

        @JsonProperty("userXskje")
        public String userXskje;

    }
}
