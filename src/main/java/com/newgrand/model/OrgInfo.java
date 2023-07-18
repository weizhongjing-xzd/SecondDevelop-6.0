package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/12 14:43
 * @Description: TODO
 */
@Setter
@Getter
public class OrgInfo {
    public String ocode;

    public String oname;

    public String orgtype;

    public String parentocode;

    public String isactive;

    public String ifcorp;

    public String codevalue;

    public String bopomofo;

    public String unisocialcredit;

    //组织性质 默认为空
    public String orgnatura;

    /**
     * 是否行政组织  false 否  true 是
     */
    private String isadminorgunit;
    /**
     * 是否封存行政组织 false 否  true 是
     */
    private String issealupadmin;
    /**
     *是否财务组织  false 否  true 是
     */
    private String iscompanyorgunit;
    /**
     *是否封存财务组织  false 否  true 是
     */
    private String issealupcompany;
    /**
     *是否成本中心组织  false 否  true 是
     */
    private String iscostcenterorgunit;
    /**
     *是否封存成本中心组织  false 否  true 是
     */
    private String issealupcost;
    /**
     *是否封存  false 否  true 是
     */
    private String isousealup;
}
