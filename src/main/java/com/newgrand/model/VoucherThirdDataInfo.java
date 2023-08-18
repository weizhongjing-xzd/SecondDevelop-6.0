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
 * @Data: 2023/1/10 9:33
 * @Description: 存放推送第三方凭证与i8凭证信息对照
 */
@Data
@TableName("i8voucher_thirddata")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoucherThirdDataInfo  implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("tabname")
    private String tabname;

    @TableField("tabphid")
    private String tabphid;

    @TableField("i8voucherid")
    private String i8voucherid;

    @TableField("i8voucherorg")
    private String i8voucherorg;

    @TableField("i8vouchertype")
    private String i8vouchertype;

    @TableField("i8voucherdate")
    private String i8voucherdate;

    @TableField("thirdno")
    private String thirdno;

    @TableField("thirdid")
    private String thirdid;

    @TableField("nginsertdt")
    private String nginsertdt;
}
