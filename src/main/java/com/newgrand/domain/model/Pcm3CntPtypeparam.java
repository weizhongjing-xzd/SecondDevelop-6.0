package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("pcm3_cnt_ptypeparam")
public class Pcm3CntPtypeparam {

    @TableId("phid")
    private String phid;

    @TableField("phid_cnt")
    private String phidCnt;

    @TableField("name")
    private String name;

    @TableField("user_lvri")
    private Date userLvri;

    @TableField("bal_percent")
    private BigDecimal balPercent;

    @TableField("bal_amt_fc")
    private BigDecimal balAmtFc;

    @TableField("name_new")
    private String nameNew;

    @TableField("bal_percent_new")
    private BigDecimal balPercentNew;

    @TableField("bal_amt_fc_new")
    private BigDecimal balAmtFcNew;
}