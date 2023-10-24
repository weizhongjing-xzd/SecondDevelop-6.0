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
 * @Data: 2023/8/29 18:29
 * @Description: TODO
 */
@Data
@TableName("ecc_loan")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EccLoan implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("billcode")
    private String billcode;

    @TableField("billname")
    private String billname;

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
