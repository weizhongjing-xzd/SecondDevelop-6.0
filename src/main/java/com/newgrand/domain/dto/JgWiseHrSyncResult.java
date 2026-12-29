package com.newgrand.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@ApiModel("交工人员基本信息同步结果")
public class JgWiseHrSyncResult {

    @ApiModelProperty("处理页数")
    private int pagesProcessed;

    @ApiModelProperty("拉取人数合计")
    private int totalFetched;

    @ApiModelProperty("保存成功（新增+更新）")
    private int successCount;

    @ApiModelProperty("新增人数（i8 无此身份证）")
    private int insertCount;

    @ApiModelProperty("更新人数（i8 已有此身份证）")
    private int updateCount;

    @ApiModelProperty("跳过（身份证或 jtUserId 为空）")
    private int skipCount;

    @ApiModelProperty("失败")
    private int failCount;

    @ApiModelProperty("明细")
    private List<JgWiseHrSyncItemResult> items = new ArrayList<>();
}