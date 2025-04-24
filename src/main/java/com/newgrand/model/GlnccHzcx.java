package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlnccHzcx {

    @TableField("billno")
    private String billno;

    @TableField("pk_org")
    private String pk_org;

    @TableId("phid")
    private Long phid;

    @TableField("bdm")
    private String bdm;

    @TableField("bill_no")
    private String bill_no;

    @TableField("creator")
    private Long creator;

    @TableField("user_nc_zh")
    private String user_nc_zh;

    @TableField("user_ncpk_bill")
    private String user_ncpk_bill;

    @TableField("user_jylx")
    private String user_jylx;

    @TableField("user_nc_billstatus")
    private String user_nc_billstatus;

    @TableField("user_nc_approvestatus")
    private String user_nc_approvestatus;

    @TableField("user_nc_settleflag")
    private String user_nc_settleflag;

    @TableField("cx")
    private String cx;

}
