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
 * @Data: 2023/8/27 21:04
 * @Description: TODO
 */
@Data
@TableName("fc3_pay_bill")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fc3PayBill implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("bill_code")
    private String billCode;

    @TableField("bill_name")
    private String billName;

}
