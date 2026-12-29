package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("gl3_voucher_det")
public class Gl3VoucherDet {

    @TableId
    private String phid;

    @TableField("phid_voucher")
    private String phidVoucher;

    @TableField("lineid")
    private int lineid;

    @TableField("phid_acco")
    private String phidAcco;

    @TableField("tr_note")
    private String trNote;

    @TableField("tr_de")
    private BigDecimal trDe = BigDecimal.ZERO;

    @TableField("tr_cr")
    private BigDecimal trCr = BigDecimal.ZERO;

    @TableField("tr_de_fc")
    private BigDecimal trDeFc = BigDecimal.ZERO;

    @TableField("tr_cr_fc")
    private BigDecimal trCrFc = BigDecimal.ZERO;

    @TableField("phid_fcur")
    private BigDecimal phidFcur;

}
