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
 * @Data: 2023/7/12 14:34
 * @Description: TODO
 */
@Data
@TableName("hr_epm_station")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrEpmStation implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("ccode")
    private String ccode;

    @TableField("systype")
    private String systype;

    @TableField("lineid")
    private String lineid;

    @TableField("assigntype")
    private String assigntype;

    @TableField("station")
    private String station;

    @TableField("bdt")
    private Date bdt;

    @TableField("position")
    private String position;

    @TableField("plevel")
    private String plevel;

    @TableField("isdeput")
    private String isdeput;

    @TableField("dept")
    private String dept;

    @TableField("must_phid")
    private String must_phid;

    @TableField("cur_orgid")
    private String cur_orgid;

    @TableField("creator")
    private String creator;

    @TableField("editor")
    private String editor;

    @TableField("ng_insert_dt")
    private Date ng_insert_dt;

    @TableField("ng_update_dt")
    private Date ng_update_dt;

    @TableField("ng_record_ver")
    private String ng_record_ver;

    @TableField("cboo")
    private String cboo;

}
