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
 * @Data: 2023/8/10 22:33
 * @Description: TODO
 */
@Data
@TableName("fc3_outer_acc")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fc3OuterAcc  implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("acc_code")
    private String accCode;

    @TableField("acc_name")
    private String accName;

    @TableField("phid_bank")
    private String phidBank;

    @TableField("accountno")
    private String accountno;

    @TableField("accountname")
    private String accountname;

    @TableField("phid_org")
    private String phidOrg;
}
