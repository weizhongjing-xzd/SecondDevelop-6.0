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
 * @Data: 2022/9/18 17:47
 * @Description: TODO
 */
@Data
@TableName("gl_extend_area")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlExtendArea implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("id")
    private String id;

    @TableField("area_code")
    private String areaCode;

    @TableField("area_name")
    private String areaName;

    @TableField("status")
    private String status;

    @TableField("ocode")
    private String ocode;

    @TableField("extend_code")
    private String extendCode;

    @TableField("source_code")
    private String sourceCode;

}
