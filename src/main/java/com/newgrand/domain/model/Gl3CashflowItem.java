package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("gl3_cashflow_item")
public class Gl3CashflowItem {

    @TableId
    private String phid;

    @TableField("bill_no")
    private String billNo;

    @TableField("bill_name")
    private String billName;

    @TableField("pid")
    private String pid;

    @TableField("bala")
    private String bala;

}
