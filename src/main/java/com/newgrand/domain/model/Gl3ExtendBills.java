package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("gl3_extend_bills")
public class Gl3ExtendBills {

    @TableId
    private String phid;

    @TableField("phid_voucher")
    private String phidVoucher;

    @TableField("phid_voucher_det")
    private String phidVoucherDet;

    @TableField("phid_acco_alter")
    private String phidAccoAlter;

    @TableField("phid_acco")
    private String phidAcco;

    @TableField("tr_note")
    private String trNote;

    @TableField("tr_de")
    private String trDe;

    @TableField("tr_cr")
    private String trCr;

    @TableField("tr_de_fc")
    private String trDeFc;

    @TableField("tr_cr_fc")
    private String trCrFc;

    @TableField("de_quan")
    private String deQuan;

    @TableField("cr_quan")
    private String crQuan;

    @TableField("phid_fcur")
    private String phidFcur;

    // 下面都是辅助项
    @TableField("phid_cashflow")
    private String phid_cashflow;

    @TableField("phid_pc")
    private String phid_pc;

    @TableField("phid_dept")
    private String phid_dept;

    @TableField("phid_emp")
    private String phid_emp;

    @TableField("phid_customer_ent")
    private String phid_customer_ent;

    @TableField("phid_supply_ent")
    private String phid_supply_ent;

    @TableField("extend_value1")
    private String extendValue1;

    @TableField("extend_value2")
    private String extendValue2;

    @TableField("extend_value3")
    private String extendValue3;

    @TableField("extend_value4")
    private String extendValue4;

    @TableField("extend_value5")
    private String extendValue5;

    @TableField("extend_value6")
    private String extendValue6;

    @TableField("extend_value7")
    private String extendValue7;

    @TableField("extend_value8")
    private String extendValue8;

    @TableField("extend_value9")
    private String extendValue9;

    @TableField("extend_value10")
    private String extendValue10;

    @TableField("extend_value11")
    private String extendValue11;

    @TableField("extend_value12")
    private String extendValue12;

    @TableField("extend_value13")
    private String extendValue13;

    @TableField("extend_value14")
    private String extendValue14;

    @TableField("extend_value15")
    private String extendValue15;

    @TableField("extend_value16")
    private String extendValue16;

    @TableField("extend_value17")
    private String extendValue17;

    @TableField("extend_value18")
    private String extendValue18;

    @TableField("extend_value19")
    private String extendValue19;

    @TableField("extend_value20")
    private String extendValue20;

    @TableField("extend_value21")
    private String extendValue21;

    @TableField("extend_value22")
    private String extendValue22;

    @TableField("extend_value23")
    private String extendValue23;

    @TableField("extend_value24")
    private String extendValue24;

    @TableField("extend_value25")
    private String extendValue25;

    @TableField("extend_value26")
    private String extendValue26;

    @TableField("extend_value27")
    private String extendValue27;

    @TableField("extend_value28")
    private String extendValue28;

    @TableField("extend_value29")
    private String extendValue29;

    @TableField("extend_value30")
    private String extendValue30;

    @TableField("extend_value31")
    private String extendValue31;

    @TableField("extend_value32")
    private String extendValue32;

    @TableField("extend_value33")
    private String extendValue33;

    @TableField("extend_value34")
    private String extendValue34;

    @TableField("extend_value35")
    private String extendValue35;

    @TableField("extend_value36")
    private String extendValue36;

    @TableField("extend_value37")
    private String extendValue37;

    @TableField("extend_value38")
    private String extendValue38;

    @TableField("extend_value39")
    private String extendValue39;

    @TableField("extend_value40")
    private String extendValue40;

    @TableField("extend_value41")
    private String extendValue41;

    @TableField("extend_value42")
    private String extendValue42;

    @TableField("extend_value43")
    private String extendValue43;

    @TableField("extend_value44")
    private String extendValue44;

    @TableField("extend_value45")
    private String extendValue45;

    @TableField("extend_value46")
    private String extendValue46;

    @TableField("extend_value47")
    private String extendValue47;

    @TableField("extend_value48")
    private String extendValue48;

    @TableField("extend_value49")
    private String extendValue49;

    @TableField("extend_value50")
    private String extendValue50;
}
