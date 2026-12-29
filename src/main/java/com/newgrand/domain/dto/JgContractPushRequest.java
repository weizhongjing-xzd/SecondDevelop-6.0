package com.newgrand.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel("交工合同推送请求")
public class JgContractPushRequest {

    @NotBlank(message = "单据主键 phid 不能为空")
    @ApiModelProperty(value = "主合同 pcm3_cnt_m.phid / 变更单 pcm3_cnt_change_m.phid", required = true)
    private String phid;
}