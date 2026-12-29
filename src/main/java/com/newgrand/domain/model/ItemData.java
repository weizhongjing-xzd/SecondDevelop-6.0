package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@TableName("itemdata")
@Data
public class ItemData {

    @TableId
    private String phid;

    @TableField("itemno")
    private String itemno;

    @TableField("itemname")
    private String itemname;

    @TableField("spec")
    private String spec;

    @TableField("phid_msunit")
    private String phid_msunit;

    @TableField("brand")
    private String brand;

    @TableField("phid_resbs")
    private String phid_resbs;

//    @JsonProperty("id")
//    @TableField("user_from_id")
//    private String id;
//
//    @JsonProperty("owner")
//    @TableField("user_from_userid")
//    private String owner;
//
//    @JsonProperty("ownerName")
//    @TableField("user_from_username")
//    private String ownerName;
//
//    @JsonProperty("deptOwner")
//    @TableField("user_from_deptid")
//    private String deptOwner;
//
//    @JsonProperty("deptOwnerName")
//    @TableField("user_from_deptname")
//    private String deptOwnerName;

}
