package com.newgrand.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class PFormSjglModel {

    @NotBlank(message = "编号不能为空")
    @JsonProperty("billNo")
    private String billNo;

    @NotBlank(message = "客户名称不能为空")
    @JsonProperty("custName")
    private String custName;

    @NotBlank(message = "项目名称不能为空")
    @JsonProperty("pcName")
    private String pcName;

    @NotBlank(message = "项目类型不能为空")
    @JsonProperty("pcType")
    private String pcType	;

    @NotBlank(message = "商机金额不能为空")
    @JsonProperty("amt")
    private BigDecimal amt;

    @JsonProperty("pcLevel")
    private String pcLevel;


}
