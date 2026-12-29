package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 合同主表 pcm3_cnt_m
 */
@Data
@TableName("pcm3_cnt_m")
public class Pcm3CntM {

    @TableId("phid")
    private String phid;

    @TableField("bill_name")
    private String billName;

    @TableField("bill_no")
    private String billNo;

    @TableField("app_status")
    private String appStatus;

    @TableField("user_zdxm")
    private String userZdxm;

    @TableField("creator")
    private String creator;

    @TableField("phid_dept")
    private String phidDept;

    @TableField("phid_org")
    private String phidOrg;

    @TableField("bill_type")
    private String billType;

    @TableField("user_sz")
    private String userSz;

    @TableField("signdt")
    private Date signdt;

    @TableField("bill_dt")
    private Date billDt;

    @TableField("remarks")
    private String remarks;

    @TableField("phid_customer_ent")
    private String phidCustomerEnt;

    @TableField("phid_supply_ent")
    private String phidSupplyEnt;

    @TableField("phid_fcur")
    private String phidFcur;

    @TableField("phid_pc")
    private String phidPc;

    @TableField("user_fplx")
    private String userFplx;

    @TableField("user_jsfs")
    private String userJsfs;

    @TableField("cnt_sum_vat_fc")
    private BigDecimal cntSumVatFc;

    @TableField("cnt_sum_fc")
    private BigDecimal cntSumFc;

    @TableField("cnt_tax_amt_fc")
    private BigDecimal cntTaxAmtFc;

    @TableField("exch_rate")
    private BigDecimal exchRate;

    @TableField("user_fs")
    private String userFs;

    @TableField("cnt_type")
    private String cntType;

    /** 交工合同编码（推送成功后回填） */
    @TableField("user_jghth")
    private String userJghth;

    /** 交投合同编码（推送成功后回填） */
    @TableField("user_jthth")
    private String userJthth;
}