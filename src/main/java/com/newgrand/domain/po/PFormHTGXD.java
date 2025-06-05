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
@TableName("p_form_htgx_d")
@ApiModel(description = "合同对应关系子表")
public class PFormHTGXD implements Serializable {

    @TableId
    @ApiModelProperty("主键")
    private String phid;

    /**
     * 编号
     */
    @TableField("u__id")
    private String u_id;

    /**
     * 报价单状态
     */
    @TableField("u_bjdzt")
    private String u_bjdzt;

    /**
     * 报价日期
     */
    @TableField("u_bjrq")
    private String u_bjrq;

    /**
     * 报价有效期
     */
    @TableField("u_bjyxq")
    private String u_bjyxq;

    /**
     * 创建时间
     */
    @TableField("u_cjsj")
    private String u_cjsj;

    /**
     * 非标说明
     */
    @TableField("u_fbsm")
    private String u_fbsm;

    /**
     * 付款方式
     */
    @TableField("u_fkfs")
    private String u_fkfs;

    /**
     * 负责人所在部门
     */
    @TableField("u_fzrbm")
    private String u_fzrbm;

    /**
     * 货期
     */
    @TableField("u_hq")
    private String u_hq;

    /**
     * 合同号
     */
    @TableField("u_hth")
    private String u_hth;

    /**
     * 交货方式
     */
    @TableField("u_jhfs")
    private String u_jhfs;

    /**
     * 客户名称
     */
    @TableField("u_km")
    private String u_km;

    /**
     * 是否作废报价单
     */
    @TableField("u_sfzfbjd")
    private String u_sfzfbjd;

    /**
     * 商机
     */
    @TableField("u_sj")
    private String u_sj;

    /**
     * 实际报价人员
     */
    @TableField("u_sjbjry")
    private String u_sjbjry;

    /**
     * 税率
     */
    @TableField("u_sr")
    private String u_sr;

    /**
     * 生效日期
     */
    @TableField("u_sxrq")
    private String u_sxrq;

    /**
     * 质保期
     */
    @TableField("u_zbq")
    private String u_zbq;

    /**
     * 作废原因
     */
    @TableField("u_zfyy")
    private String u_zfyy;

}
