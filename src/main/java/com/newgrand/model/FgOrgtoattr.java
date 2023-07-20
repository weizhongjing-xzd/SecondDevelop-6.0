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
 * @Data: 2022/9/5 10:15
 * @Description: i8 组织机构
 */
@Data
@TableName("fg_orgtoattr")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FgOrgtoattr implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("ocode")
    private String ocode;

    @TableField("orgtype")
    private String orgtype;

    @TableField("attrcode")
    private String attrcode;

    @TableField("ng_update_dt")
    private Date ngUpdateDt;

    @TableField("ng_insert_dt")
    private Date ngInsertDt;

    @TableField("ng_record_ver")
    private String ngRecordVer;

    @TableField("creator")
    private String creator;

    @TableField("editor")
    private String editor;

    @TableField("org_id")
    private String orgId;
}
