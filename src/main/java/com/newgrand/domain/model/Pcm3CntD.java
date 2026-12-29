package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("pcm3_cnt_d")
public class Pcm3CntD {

    @TableId("phid")
    private String phid;

    @TableField("pphid")
    private String pphid;

    @TableField("taxrate")
    private BigDecimal taxrate;

    @TableField("amt_vat_fc")
    private BigDecimal amtVatFc;

    @TableField("amt_fc")
    private BigDecimal amtFc;

    @TableField("taxamt")
    private BigDecimal taxamt;
}