package com.newgrand.model;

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

    @TableField("cno")
    private String cno;

    @TableField("cname")
    private String cname;

    @TableField("sexno")
    private String sexno;

    @TableField("dept")
    private String dept;

    @TableField("cboo")
    private String cboo;

    @TableField("emptype")
    private String emptype;

    @TableField("cardno")
    private String cardno;

    @TableField("cardtype")
    private String cardtype;

    @TableField("empstatus")
    private String empstatus;

    @TableField("cdt")
    private Date cdt;

    @TableField(value = "mobileno",exist = false)
    private String mobileno;

    @TableField("user_easid")
    private String userEasid;

    @TableField("user_easloginid")
    private String userEasloginid;

}
