package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 合同变更主表 pcm3_cnt_change_m
 */
@Data
@TableName("pcm3_cnt_change_m")
public class Pcm3CntChangeM {

    @TableId("phid")
    private String phid;

    @TableField("bill_no")
    private String billNo;

    @TableField("bill_name")
    private String billName;

    @TableField("app_status")
    private String appStatus;

    @TableField("user_zdxm")
    private String userZdxm;

    @TableField("phid_cnt")
    private String phidCnt;

    @TableField("phid_org")
    private String phidOrg;

    @TableField("bill_dt")
    private Date billDt;

    @TableField("remarks")
    private String remarks;

    @TableField("creator")
    private String creator;

    @TableField("phid_fcur")
    private String phidFcur;

    @TableField("new_cnt_amt_vat")
    private BigDecimal newCntAmtVat;

    @TableField("ori_cnt_amt_vat")
    private BigDecimal oriCntAmtVat;

    @TableField("amt_vat_fc")
    private BigDecimal amtVatFc;

    @TableField("amt_fc")
    private BigDecimal amtFc;
}