package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("fg_fcur")
public class FgFcur {
    @TableId
    private String phid;
    @TableField("fc_code")
    private String fc_code;
    @TableField("fc_name")
    private String fc_name;

}
