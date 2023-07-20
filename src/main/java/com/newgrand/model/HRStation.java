package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zhanglixin
 * @Data: 2022/12/29 15:42
 * @Description: TODO
 */
@Data
@TableName("hrstation")
@Builder
public class HRStation implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("uuid")
    private String uuid;

    /**
     * 主键  可以是第三方主键 或者是编码
     */
    @TableField("pk")
    private String pk;
    /**
     * 编码
     */
    @TableField("code")
    private String code;
    /**
     * 名称
     */
    @TableField("name")
    private String name;

    /**
     * 第三方上级主键
     */
    @TableField("pkfather")
    private String pkfather;

    /**
     * 第三方上级编码
     */
    @TableField("codefather")
    private String codefather;

    /**
     * 第三方部门主键
     */
    @TableField("deptid")
    private String deptid;

    /**
     * 对应i8的状态  0禁用 1启用
     */
    @TableField("isactive")
    private String isactive;

    @TableField("isrespposition")
    private String isrespposition;

    @TableField("flastUpdateTime")
    private String flastUpdateTime;


}
