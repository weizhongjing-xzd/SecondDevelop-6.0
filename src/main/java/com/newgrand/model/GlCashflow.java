package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: zhanglixin
 * @Data: 2023/4/9 20:02
 * @Description: TODO
 */
@Data
@TableName("gl_cashflow")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlCashflow implements Serializable {

    private static final long serialVersionUID = 1L;
    @TableId("id")
    private String id;

    @TableField("cashflow_code")
    private String cashflowCode;

    @TableField("cashflow_name")
    private String cashflowName;

    @TableField("property")
    private String property;

    @TableField("mst_slv")
    private String mstSlv;

    @TableField("bala")
    private String bala;

    @TableField("state")
    private String state;

    @TableField("sys_def")
    private String sysDef;

    @TableField("last_level")
    private String lastLevel;
}
