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
 * @Data: 2023/8/4 10:46
 * @Description: TODO
 */
@Data
@TableName("project_table")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectTable implements Serializable {

    private static final long serialVersionUID = 1L;


    @TableId("phid")
    private String phid;

    @TableField("pc_no")
    private String pcNo;

    @TableField("project_name")
    private String projectName;

    @TableField("cat_phid")
    private String catPhid;

    @TableField("imposetype")
    private String imposetype;

    @TableField("bill_flg")
    private String billFlg;

    @TableField("user_push_eas_flag")
    private String userPushEasFlag;

    @TableField("user_push_eas_time")
    private String userPushEasTime;

    @TableField("user_eas_code")
    private String userEasCode;

    @TableField("user_eas_id")
    private String userEasId;
}
