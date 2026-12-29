package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("esb_obj_mapping")
public class AccObjMappingView {

    @TableId
    @TableField("i8c")
    private String i8c;

    @TableField("esb")
    private String esb;

}
