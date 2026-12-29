package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@TableName("eton_customer")
@JsonIgnoreProperties(ignoreUnknown = true)
public class EtonCustomer {
    @TableId
    private String id;
    @TableField("number")
    private String number;
    @TableField("name")
    private String name;
    @TableField("createorg_name")
    private String createorg_name;
    @TableField("group_number")
    private String group_number;
    @TableField("group_name")
    private String group_name;
    @TableField("status")
    private String status;
    @TableField("enable")
    private String enable;
    @TableField("societycreditcode")
    private String societycreditcode;
}
