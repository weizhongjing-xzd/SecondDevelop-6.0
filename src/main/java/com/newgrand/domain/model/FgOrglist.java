package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName("fg_orglist")
@Data
public class FgOrglist {

    @TableId
    private String phid;

    @TableField("ocode")
    private String ocode;

    @TableField("oname")
    private String oname;

    @TableField("ifcorp")
    private String ifcorp;

    @TableField("user_jgorgid")
    private String user_jgorgid;

}
