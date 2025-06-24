package com.newgrand.domain.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CustomDTO {

    @JsonProperty("compID")
    @JSONField(name = "compID")
    private String compID;

    @JsonProperty("compNo")
    @JSONField(name = "compNo")
    private String compNo;

    @JsonProperty("compName")
    @JSONField(name = "compName")
    private String compName;

    @JsonProperty("classId")
    @JSONField(name = "classId")
    private String classId;

    @JsonProperty("unisocialCredit")
    @JSONField(name = "unisocialCredit")
    private String unisocialCredit;

    @JsonProperty("simpleName")
    @JSONField(name = "simpleName")
    private String simpleName;



}
