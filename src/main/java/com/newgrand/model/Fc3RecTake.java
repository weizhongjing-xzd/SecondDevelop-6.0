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
 * @Data: 2023/9/6 22:48
 * @Description: TODO
 */
@Data
@TableName("fc3_rec_take")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fc3RecTake implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("bill_code")
    private String billCode;

    @TableField("user_push_eas_flag")
    private String userPushEasFlag;

    @TableField("user_push_eas_time")
    private String userPushEasTime;

    @TableField("user_eas_id")
    private String userEasId;

    @TableField("user_push_eas_msg")
    private String userPushEasMsg;

    @TableField("user_push_br_flag")
    private String userPushBrFlag;

    @TableField("user_push_br_time")
    private String userPushBrTime;

    @TableField("user_push_br_msg")
    private String userPushBrMsg;
}
