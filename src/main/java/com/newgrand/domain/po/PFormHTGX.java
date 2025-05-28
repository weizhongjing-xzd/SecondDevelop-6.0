package com.newgrand.domain.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author 赵洋
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("p_form_htgx")
@ApiModel(description = "合同对应关系主表")
public class PFormHTGX implements Serializable {

    @TableId
    @ApiModelProperty("主键")
    private String phid;

    /**
     * 编号
     */
    @TableField("u__id")
    private String u_id;

}
