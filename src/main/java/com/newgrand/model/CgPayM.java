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
 * @Data: 2023/8/31 14:45
 * @Description: TODO
 */
@Data
@TableName("cg_pay_m")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CgPayM implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("bill_no")
    private String billNo;

    @TableField("title")
    private String title;

    @TableField("phid_pc")
    private String phidPc;

    @TableField("user_push_eas_flag")
    private String userPushEasFlag;

    @TableField("user_push_eas_time")
    private String userPushEasTime;

    @TableField("user_eas_id")
    private String userEasId;
}
