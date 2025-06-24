package com.newgrand.domain.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("project_table")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectTable implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("pc_no")
    private String pc_no;

    @TableField("project_name")
    private String project_name;

    @TableField("project_address")
    private String project_address;

    @TableField("countryid")
    private String countryid;

    @TableField("provinceid")
    private String provinceid;

    @TableField("cityid")
    private String cityid;

    @TableField("regionid")
    private String regionid;

    @TableField("longitude")
    private String longitude;

    @TableField("latitude")
    private String latitude;

    @TableField("building_area")
    private String building_area;


    @TableField("cat_phid")
    private String cat_phid;

    @TableField("fill_psn")
    private String fill_psn;

    @TableField("ng_insert_dt")
    private Date ng_insert_dt;

    @TableField("ng_update_dt")
    private Date ng_update_dt;

    @TableField("project_manager")
    private String project_manager;


    @TableField("phid_fi_ocode")
    private String phid_fi_ocode;


    @TableField("phid_company")
    private String phid_company;


    @TableField("phid_type")
    private String phid_type;


    @TableField("app_status")
    private String app_status;

    @TableField("stat")
    private String stat;

    @TableField("msunit")
    private String msunit;

    @TableField("creator")
    private String creator;

    @TableField("editor")
    private String editor;

    @TableField("fact_end_dt")
    private Date fact_end_dt;

    @TableField("start_date")
    private Date start_date;

    @TableField("end_date")
    private Date end_date;

    @TableField("fact_start_dt")
    private Date fact_start_dt;

    @TableField("bill_flg")
    private String bill_flg;

    @TableField("user_qygs")
    private String user_qygs;

    @TableField("user_ywbk")
    private String user_ywbk;

    @TableField("user_htlx")
    private String user_htlx;

    @TableField("user_htzje")
    private Double user_htzje;

    @TableField("user_khmc")
    private String user_khmc;

}
