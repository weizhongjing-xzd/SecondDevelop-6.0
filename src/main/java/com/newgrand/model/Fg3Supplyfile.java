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
 * @Data: 2023/4/25 14:27
 * @Description: TODO
 */
@Data
@TableName("fg3_supplyfile")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fg3Supplyfile implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("ent_id")
    private String entId;

    @TableField("org_id")
    private String orgId;

    @TableField("accstop")
    private String accstop;

    @TableField("user_push_eas_flag")
    private String userPushEasFlag;

    @TableField("user_push_eas_time")
    private String userPushEasTime;
}
