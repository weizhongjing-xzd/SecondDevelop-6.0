package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/3 14:05
 * @Description: i8员工信息
 */
@Data
@TableName("hr_epm_main")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrEpmMain implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("bill_no")
    private String bill_no;

    @TableField("bill_name")
    private String bill_name;

    @TableField("sexno")
    private String sexno;

    @TableField("phid_dept")
    private String phid_dept;

    @TableField("phid_org")
    private String phid_org;

    @TableField("emptype")
    private String emptype;

    @TableField("user_jgbm")
    private String user_jgbm;

    @TableField("cardno")
    private String cardno;

    @TableField("cardtype")
    private String cardtype;

    @TableField("empstatus")
    private String empstatus;

    @TableField("dimissdt")
    private Date dimissdt;

    @TableField("ng_insert_dt")
    private Date ng_insert_dt;

    @TableField("ng_update_dt")
    private Date ng_update_dt;


}
