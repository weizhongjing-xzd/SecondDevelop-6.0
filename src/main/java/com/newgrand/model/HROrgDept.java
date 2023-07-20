package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zhanglixin
 * @Data: 2022/12/29 15:42
 * @Description: TODO
 */
@Data
@TableName("hrorgdept")
@Builder
public class HROrgDept implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("uuid")
    private String uuid;

    /**
     * 主键  可以是第三方主键 或者是编码
     */
    @TableField("pk")
    private String pk;
    /**
     * 编码
     */
    @TableField("code")
    private String code;
    /**
     * 名称
     */
    @TableField("name")
    private String name;
    /**
     * 简称
     */
    @TableField("codevalue")
    private String codevalue;
    /**
     * 第三方上级主键
     */
    @TableField("pkfather")
    private String pkfather;

    /**
     * 第三方上级编码
     */
    @TableField("codefather")
    private String codefather;

    /**
     * 对应i8的状态  0禁用 1启用
     */
    @TableField("isactive")
    private String isactive;

    /**
     * 组织部门类型  组织Y  部门N
     */
    @TableField("orgtype")
    private String orgtype;

    /**
     * 第三方系统排序号
     */
    @TableField("showorder")
    private String showorder;

    @TableField("user_br_id")
    private String userBrId;

    /**
     * 是否行政组织  false 否  true 是
     */
    @TableField("isadminorgunit")
    private String isadminorgunit;
    /**
     * 是否封存行政组织 false 否  true 是
     */
    @TableField("issealupadmin")
    private String issealupadmin;
    /**
     *是否财务组织  false 否  true 是
     */
    @TableField("iscompanyorgunit")
    private String iscompanyorgunit;
    /**
     *是否封存财务组织  false 否  true 是
     */
    @TableField("issealupcompany")
    private String issealupcompany;
    /**
     *是否成本中心组织  false 否  true 是
     */
    @TableField("iscostcenterorgunit")
    private String iscostcenterorgunit;
    /**
     *是否封存成本中心组织  false 否  true 是
     */
    @TableField("issealupcost")
    private String issealupcost;
    /**
     *是否封存  false 否  true 是
     */
    @TableField("isousealup")
    private String isousealup;

    @TableField("lastupdatetime")
    private String lastupdatetime;

}
