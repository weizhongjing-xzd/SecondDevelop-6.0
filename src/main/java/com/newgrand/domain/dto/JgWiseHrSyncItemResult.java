package com.newgrand.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("单条人员同步结果")
public class JgWiseHrSyncItemResult {

    @ApiModelProperty("交工 jtUserId")
    private String jtUserId;

    @ApiModelProperty("姓名")
    private String personName;

    @ApiModelProperty("状态：SUCCESS / SKIP / FAIL")
    private String status;

    @ApiModelProperty("操作：INSERT / UPDATE（仅 SUCCESS 时有值）")
    private String operation;

    @ApiModelProperty("说明")
    private String message;

    @ApiModelProperty("i8 phid（成功时）")
    private String i8Phid;
}