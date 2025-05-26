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
@TableName("p_form_tsjk")
@ApiModel(description = "推送接口表单")
public class PFormTSJK implements Serializable {

    @TableId
    @ApiModelProperty("主键")
    private String phid;

    /**
     * 接口名
     */
    @TableField("u_jkm")
    private String u_jkm;

    /**
     * 单据编号
     */
    @TableField("bill_no")
    private String bill_no;

    /**
     * 别名
     */
    @TableField("u_bm")
    private String u_bm;

    /**
     * 单据名称
     */
    @TableField("bill_name")
    private String bill_name;

    /**
     * 关联主表
     */
    @TableField("u_glzb")
    private String u_glzb;

    /**
     * 取数SQL
     */
    @TableField("u_qssql")
    private String u_qssql;

    /**
     * 推送地址
     */
    @TableField("u_tsdz")
    private String u_tsdz;

    /**
     * 服务名称
     */
    @TableField("u_servicename")
    private String u_servicename;

}
