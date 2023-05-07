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
 * @Data: 2022/9/5 10:25
 * @Description: 组织关系树
 */
@Data
@TableName("fg_orgrelatitem")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FgOrgrelatitem implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("relatid")
    private String relatid;

    @TableField("ocode")
    private String ocode;

    @TableField("parentorg")
    private String parentorg;

    @TableField("relatindex")
    private String relatindex;

    @TableField("relid")
    private String relid;

    @TableField("ordertype")
    private String ordertype;

    @TableField("org_id")
    private String orgId;

    @TableField("parent_orgid")
    private String parentOrgid;

    @TableField("attrcode")
    private String attrcode;

    @TableField("system_orgtype")
    private String systemOrgtype;

    @TableField("mainphid")
    private String mainphid;

    @TableField("ng_record_ver")
    private String ngRecordVer;

    @TableField("belongto_cuid")
    private String belongtoCuid;

    @TableField("allname")
    private String allname;

    @TableField("cur_orgid")
    private String curOrgid;

    @TableField("creator")
    private String creator;

    @TableField("editor")
    private String editor;

    @TableField("ng_insert_dt")
    private String ngInsertDt;

    @TableField("ng_update_dt")
    private String ngUpdateDt;

    @TableField("alldeptname")
    private String alldeptname;

}
