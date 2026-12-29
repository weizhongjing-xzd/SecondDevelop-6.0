package com.newgrand.domain.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/8/11 16:34
 */
@Data
@ApiModel("统一返回")
public class I8ReturnModel {
    @ApiModelProperty(value = "业务编码，0 为成功", example = "0")
    private String code = "0";

    @ApiModelProperty(value = "是否成功", example = "true")
    private Boolean IsOk = true;

    @ApiModelProperty(value = "结果码，S 成功", example = "S")
    private String ErrorCode = "S";

    @ApiModelProperty(value = "提示信息", example = "接收成功")
    private String Message;

    @ApiModelProperty(value = "扩展数据")
    private Object data;

    @ApiModelProperty(value = "i8 主键 PhId（保存成功时可返回）", example = "750231025000001")
    private String phid;
}
