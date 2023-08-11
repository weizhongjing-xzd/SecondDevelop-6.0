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
 * @Data: 2022/9/18 14:40
 * @Description: TODO
 */
@Data
@TableName("gl_trn_all")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlTrnAll  implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("id")
    private String id;

    @TableField("tr_date")
    private Date trDate;

    @TableField("fc_code")
    private String fcCode;

    @TableField("tr_bills")
    private String trBills;

    @TableField("ocode")
    private String ocode;

    @TableField("tr_note")
    private String trNote;

    @TableField("exch_rate")
    private String exchRate;

    @TableField("quantity")
    private String quantity;

    @TableField("unit_price")
    private String unitPrice;

    @TableField("ac_code")
    private String acCode;

    @TableField("tr_de")
    private String trDe;

    @TableField("tr_cr")
    private String trCr;

    @TableField("tr_num")
    private String trNum;

    @TableField("tr_type")
    private String trType;

    @TableField("accper")
    private String accper;

    @TableField("uyear")
    private String uyear;

    @TableField("fc_money")
    private String fcMoney;
}
