package com.newgrand.domain.dbo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @author zbs
 * @date 2022-11-20 12:20:13
 */
@Data
@TableName("HR_EPM_MAIN")
public class HrEpmMainEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	@TableId
	private Long phid;

	private String ccode;

	private String cno;

	private String cname;

	private String lname;

	private String fname;

	private String evername;

	private String sexno;

	private Long cboo;

	private Long dept;

	private Long emptype;

	private String cardno;

	private Long cardtype;

	private String cdt;

	private Long leadduty;

	private Long jobtitle;

	private Long speclass;

	private Long wagclass;

	private Long admclass;

	private String dimissdt;

	private String retiredt;

	private Long empstatus;

	private String evalcode;

	private String empno;

	private String timecard;

	private String ismothball;

	private Long jobclass;

	private String defaproj;

	private String termindt;

	private Long isupdate;

	private String ac_need;

	private String verdtm;

	private String forbid;

	private String forbiddt;

	private Long max_borrow;

	private String isoperator;

	private Long def_num1;

	private String def_date1;

	private Long def_int1;

	private String def_str1;

	private String def_str2;

	private String def_str3;

	private Long seq;

	private String cdescript;

	private String c_status;

	private String editflag;

	private String isdefault;

	private String account;

	private String level_code;

	private Long emp_type;

	private String rank;

	private Long wage;

	private String classgroup;

	private String pc;

	private String fin_emp;

	private String station_type;

	private String work_type;

	private String work_kind;

	private Long emp_age;

	private String wf_flg;

	private String asr_flg;

	private String isblacklist;

	private Long fillemp;

	private String synetcall;

	private String jdt;

	private String bopomofo;

	private String busykey;

	private String chgtype;

	private String ispay;

	private String executedt;

	private String freeshow;

	private Long traindrec;

	private Long specman;

	private Long specprofe;

	private Long recruittype;

	private String sys_id_key;

	private String sys_use_mark;

	private String projectmanager;

	private String invoiceagent;

	private Long saletype;

	private String pk1;

	private Long askprice;

	private String lawtest;

	private String lawno;

	private Long cur_orgid;

	private Long creator;

	private Long editor;

	private String ng_insert_dt;

	private String ng_update_dt;

	private Long ng_record_ver;

	private Long ocode_id;

	private Long jobspecial;

	private Long talenttype;

	private String partyrelation;

	private String isbuyoperator;

	private String py;

	private String joincheckwork;

	private Long deptgroup;

	private Long skilltype;

	private Long skilldata;

	private String petname;

	private Long checker;

	private String fulldt;

	private String checkerdt;

	private Long ng_phid_cu;

	private Long ng_phid_bp;

	private Long ng_phid_org;

	private Long ng_phid_ui_scheme;

	private Long ng_phid_original;

	private Long ng_orgid_original;

	private String ng_sv_search_key;

	private String ng_sd_search_key;

	private Long ng_share_sign;

	private Long timegroupphid;

	private String workflow;

	private String shortname;

	private Long status;

	private String tax_payer_num;

	private Long is_disability;

	private Long is_martyrs;

	private Long is_lonelyold;

	private String disabilityid;

	private String martyrsid;

	private String dingtalkid;

	private String iswechat;

	private String deathdt;

	private Long seqdept;

	private String orgin;

	private String user_zsjbm;

	private String crm_id;

	private Long crm_ver;

	private String editapprovekey;

	private Long phid_report_org;

	private Long employment_situation;

	private Long employment_type;

	private String extra_no;

	private String extra_date;

	private Long special_talent_type;

	private Long is_extra;

	private String image_type;

	private String phid_proj_roles;

	private Long workcity;

	private String bill_no;

	private String bill_name;

	private Long phid_dept;

	private Long phid_org;

	private Long phid_app;

	private Long app_status;

	private String app_dt;

	private String wf_flag;


}
