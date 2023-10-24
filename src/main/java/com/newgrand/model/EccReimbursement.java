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
 * @Data: 2023/8/31 11:01
 * @Description: TODO
 */
@Data
@TableName("ecc_reimbursement")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EccReimbursement implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("bill_code")
    private String billCode;

    @TableField("bill_name")
    private String billName;

    @TableField("bill_type")
    private String billType;

    @TableField("phid_org")
    private String phidOrg;

    @TableField("phid_project")
    private String phidProject;

    @TableField("user_push_eas_flag")
    private String userPushEasFlag;

    @TableField("user_push_eas_time")
    private String userPushEasTime;

    @TableField("user_eas_id")
    private String userEasId;

    @TableField("user_bxzl")
    private String userBxzl;
}
