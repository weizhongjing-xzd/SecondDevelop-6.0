package com.newgrand.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
public class OrgSyncRequest {

    @NotBlank(message = "组织编码不能为空")
    @JsonProperty("oCode")
    private String oCode;

    @NotBlank(message = "组织名称不能为空")
    @JsonProperty("oName")
    private String oName;

    @NotBlank(message = "组织类型不能为空")
    @Pattern(regexp = "^[YN]$", message = "组织类型只能是Y或N")
    @JsonProperty("orgType")
    private String orgType;

    @NotBlank(message = "社会统一信用代码不能为空")
    @JsonProperty("unisocialCredit")
    private String unisocialCredit;

    @JsonProperty("parentOrg")
    private String parentOrg;
}
