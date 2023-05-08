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
 * @Data: 2022/9/5 11:25
 * @Description: TODO
 */
@Data
@TableName("fg3_enterprise")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fg3Enterprise implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("fromtype")
    private String fromtype;

    @TableField("fromorg_id")
    private String fromorgId;

    @TableField("compno")
    private String compno;

    @TableField("compname")
    private String compname;

    @TableField("simpname")
    private String simpname;

    @TableField("unisocialcredit")
    private String unisocialcredit;

    @TableField("ng_update_dt")
    private String ngUpdateDt;

    @TableField("user_qylx")
    private String userQylx;

    @TableField("user_xyzt")
    private String userXyzt;

    @TableField("user_hzzt")
    private String userHzzt;

    @TableField("user_sf")
    private String userSf;

}
