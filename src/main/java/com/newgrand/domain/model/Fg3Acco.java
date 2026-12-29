package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("fg3_acco")
public class Fg3Acco {

    @TableId
    private String phid;

    @TableField("ac_code")
    private String acCode;

    @TableField("ac_name")
    private String acName;

}
