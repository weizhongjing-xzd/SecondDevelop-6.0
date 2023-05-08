package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zhanglixin
 * @Data: 2023/5/6 12:31
 * @Description: TODO
 */
@Data
@TableName("fg3_supplyfile_category")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fg3SupplyfileCategory implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("ent_id")
    private String entId;

    @TableField("org_id")
    private String orgId;

    @TableField("category_id")
    private String categoryId;

    @TableField("creator")
    private String creator;

    @TableField("editor")
    private String editor;

    @TableField("ng_insert_dt")
    private Date ngInsertDt;

    @TableField("ng_update_dt")
    private Date ngUpdateDt;

    @TableField("ng_record_ver")
    private String ngRecordVer;

    @TableField("phid_supplyrank")
    private String phidSupplyrank;
}
