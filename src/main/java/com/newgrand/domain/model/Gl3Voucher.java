package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("gl3_voucher")
public class Gl3Voucher {

    @TableId
    private String phid;

    @TableField("tr_date")
    private String trDate;

    @TableField("tr_num")
    private String trNum;

    @TableField("phid_tr_type")
    private String trType;

    @TableField("uyear")
    private String uyear;

    @TableField("accper")
    private String accper;

    @TableField("phid_org")
    private String phidOrg;

    @TableField("tr_bills")
    private int trBills;

    @TableField("is_cashflow")
    private String isCashflow;

    @TableField("is_adjust")
    private String isAdjust;

    @TableField("phid_user")
    private String phidUser;

    @TableField("version")
    private String version;

    // 凭证种类（普通凭证:0，冲红凭证:1，被冲红凭证:2）
    @TableField("type")
    private String type;

    @TableField("produce_date")
    private String produceDate;


    @TableField("user_fhid")
    private String user_fhid;

    @TableField("user_fhxx")
    private String user_fhxx;

    @TableField("user_tszt")
    private String user_tszt;

    @TableField("user_fhpzh")
    private String user_fhpzh;

}
