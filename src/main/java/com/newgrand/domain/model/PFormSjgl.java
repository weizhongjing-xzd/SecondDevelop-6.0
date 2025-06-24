package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("p_form_sjgl")
public class PFormSjgl {

    @TableId
    private String phid;

    @TableField("u_bh")
    private String u_bh;

    @TableField("u_khmc")
    private String u_khmc;

    @TableField("u_sjje")
    private BigDecimal u_sjje;

    @TableField("u_xmjb")
    private String u_xmjb;

    @TableField("u_xmmc")
    private String u_xmmc;

    @TableField("u_xnlx")
    private String u_xnlx;

}
