package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: zhanglixin
 * @Data: 2023/1/9 20:41
 * @Description: 凭证保存时根据凭证信息反查业务单据表名和主键信息
 */
@Data
@TableName("i8voucher_bussiness")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoucherBusinessInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableField("filltable")
    private String filltable;

    @TableField("bizpk")
    private String bizpk;

    @TableField("voucherdate")
    private String voucherdate;

    @TableField("dealnum")
    private String dealnum;

    @TableField("ocode")
    private String ocode;

    @TableField("trtype")
    private String trtype;

}
