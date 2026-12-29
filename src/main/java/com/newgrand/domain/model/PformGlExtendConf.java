package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("p_form_gl_extend_sql")
public class PformGlExtendConf {

    @TableId
    private String phid;

    @TableField("u_name")
    private String name;

    @TableField("u_extend_code")
    private String extendCode;

    @TableField("u_type")
    private String type;

    @TableField("u_sql")
    private String querySql;

    @TableField("u_ispush_sql")
    private String isPushSql;

}
