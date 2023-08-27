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
 * @Data: 2023/8/27 16:37
 * @Description: TODO
 */
@Data
@TableName("fc3_inner_acc")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fc3InnerAcc implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("code")
    private String code;

    @TableField("name")
    private String name;

    @TableField("phid_org")
    private String phidOrg;

    @TableField("phid_proj_main")
    private String phidProjMain;

}
