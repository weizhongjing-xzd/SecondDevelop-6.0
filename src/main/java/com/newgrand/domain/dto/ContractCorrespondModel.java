package com.newgrand.domain.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ContractCorrespondModel {

    @NotBlank(message = "合同清单id")
    @JsonProperty("billNo")
    private String billNo;

    @NotBlank(message = "报价单状态不能为空")
    @JsonProperty("u_bjdzt")
    private String uBjdzt;

    @NotBlank(message = "报价日期不能为空")
    @JsonProperty("u_bjrq")
    private String uBjrq;

    @NotBlank(message = "报价有效期不能为空")
    @JsonProperty("u_bjyxq")
    private String uBjyxq;

    @NotBlank(message = "创建时间不能为空")
    @JsonProperty("u_cjsj")
    private String uCjsj;

    @NotBlank(message = "非标说明不能为空")
    @JsonProperty("u_fbsm")
    private String uFbsm;

    @NotBlank(message = "付款方式不能为空")
    @JsonProperty("u_fkfs")
    private String uFkfs;

    @NotBlank(message = "负责人所在部门不能为空")
    @JsonProperty("u_fzrbm")
    private String uFzrbm;

    @NotBlank(message = "货期不能为空")
    @JsonProperty("u_hq")
    private String uHq;

    @NotBlank(message = "合同号不能为空")
    @JsonProperty("u_hth")
    private String uHth;

    @NotBlank(message = "交货方式不能为空")
    @JsonProperty("u_jhfs")
    private String uJhfs;

    @NotBlank(message = "客户名称不能为空")
    @JsonProperty("u_km")
    private String uKm;

    @NotBlank(message = "是否作废报价单不能为空")
    @JsonProperty("u_sfzfbjd")
    private String uSfzfbjd;

    @NotBlank(message = "商机不能为空")
    @JsonProperty("u_sj")
    private String uSj;

    @NotBlank(message = "实际报价人员不能为空")
    @JsonProperty("u_sjbjry")
    private String uSjbjry;

    @NotBlank(message = "税率不能为空")
    @JsonProperty("u_sr")
    private String uSr;

    @NotBlank(message = "生效日期不能为空")
    @JsonProperty("u_sxrq")
    private String uSxrq;

    @NotBlank(message = "质保期不能为空")
    @JsonProperty("u_zbq")
    private String uZbq;

    @NotBlank(message = "作废原因不能为空")
    @JsonProperty("u_zfyy")
    private String uZfyy;

    @JsonProperty("ContractCorrespondDetails")
    private List<ContractCorrespondDetail> contractCorrespondDetails;

    @Data
    public static class ContractCorrespondDetail {
        @NotBlank(message = "合同清单不能为空")
        @JsonProperty("u_htqd")
        public String uHtqd;

        @NotBlank(message = "合同清单编号不能为空")
        @JsonProperty("u_id")
        public String u_id;

        @NotBlank(message = "产品名称不能为空")
        @JsonProperty("u_cpmc")
        public String uCpmc;

        @NotBlank(message = "总折扣小计不能为空")
        @JsonProperty("u_zkdxj")
        public String uZkdxj;

        @NotBlank(message = "额外折扣不能为空")
        @JsonProperty("u_ewzk")
        public String uEwzk;

        @NotBlank(message = "税率不能为空")
        @JsonProperty("u_sl")
        public String uSl;

        @NotBlank(message = "品牌不能为空")
        @JsonProperty("u_ph")
        public String uPh;

        @NotBlank(message = "查找关联客户不能为空")
        @JsonProperty("u_czglkh")
        public String uCzglkh;

        @NotBlank(message = "单位不能为空")
        @JsonProperty("u_dw")
        public String uDw;

        @NotBlank(message = "产品科号不能为空")
        @JsonProperty("u_cpkh")
        public String uCpkh;

        @NotBlank(message = "报价单编号不能为空")
        @JsonProperty("u_bjdbh")
        public String uBjdbh;

        @NotBlank(message = "报价单明细编码不能为空")
        @JsonProperty("u_bjdmxbm")
        public String uBjdmxbm;

        @NotBlank(message = "产品编号不能为空")
        @JsonProperty("u_cpbh")
        public String uCpbh;

        @NotBlank(message = "备注不能为空")
        @JsonProperty("u_bz")
        public String uBz;

        @NotBlank(message = "产品标识不能为空")
        @JsonProperty("u_cpbs")
        public String uCpbs;

        @NotBlank(message = "产品规格不能为空")
        @JsonProperty("u_cpgg")
        public String uCpgg;

        @NotBlank(message = "产品识别号不能为空")
        @JsonProperty("u_cpsbh")
        public String uCpsbh;
    }
}
