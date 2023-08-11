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
 * @Data: 2023/4/17 13:33
 * @Description: TODO
 */
@Data
@TableName("p_form_i8_ncc_asstype_rel")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PFormI8NccAsstypeRel implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("u_area_code")
    private String areaCode;

    @TableField("u_area_name")
    private String areaName;

    @TableField("u_extend_code")
    private String extendCode;

    @TableField("u_ncc_area_code")
    private String nccAreaCode;

    @TableField("u_ncc_area_name")
    private String nccAreaName;

    @TableField("u_querysql")
    private String querysql;
}