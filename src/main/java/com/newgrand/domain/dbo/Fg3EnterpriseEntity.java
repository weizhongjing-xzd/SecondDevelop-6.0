package com.newgrand.domain.dbo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * 
 * @author zbs
 * @date 2022-11-18 21:21:12
 */
@Data
@TableName("FG3_ENTERPRISE")
public class Fg3EnterpriseEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	@TableId
	private Long phid;

	private String fromtype;

	private Long fromorg_id;

	private Long creator;

	private Long editor;

	private String ng_insert_dt;

	private String ng_update_dt;

	private Long ng_record_ver;

	private String compno;

	private String compname;

	private String simpname;

	private String simpname2;

	private String helpcode;

	private String oldname;

	private Long person_flg;

	private Long region_id;

	private String address;

	private String url;

	private String email;

	private Long scale_id;

	private Long enternature_id;

	private Long tradetype_id;

	private Long tradegrade_id;

	private Long parentcomp_id;

	private Long istemp;

	private String establishdate;

	private String unisocialcredit;

	private String taxno;

	private String unitcode;

	private String shopno;

	private Long taxpayertype;

	private String taxpayername;

	private Long taxbank_id;

	private String taxaccountno;

	private String taxaddress;

	private String taxtelephone;

	private Long regmoney;

	private String regdt;

	private String regscope;

	private String person;

	private String cardtype;

	private String cardno;

	private Long auditflg;

	private Long auditpsn_id;

	private String auditdt;

	private Long accstop;

	private String remarks;

	private Long isparent;

	private Long isselfcomp;

	private Long investper;

	private Long badfinper;

	private Long profitper;

	private String begindate;

	private String sercode;

	private String dwcode;

	private Long relorg_id;

	private Long def_int1;

	private String def_date1;

	private Long def_num1;

	private String def_str1;

	private String def_str2;

	private Long isfactory;

	private String taxbankname;

	private Long nation_id;

	private Long province_id;

	private Long city_id;

	private Long relemp_id;

	private Long cur_orgid;

	private Long ng_phid_org;

	private Long ng_phid_cu;

	private Long ng_phid_bp;

	private Long ng_phid_original;

	private Long accstoppsn_id;

	private String accstopenddt;

	private Long ng_orgid_original;

	private Long ng_phid_ui_scheme;

	private String ng_sv_search_key;

	private String ng_sd_search_key;

	private Long ng_share_sign;

	private String accstopbdt;

	private String user_zsjbm;

	private String user_lb;

	private String ic_change_dt;

	private Long isblacklist;

	private Long blacklist_flag;

	private Long hidden_flag;

	private String list_filter_val;

	private String query_field1_val;

	private String query_field2_val;

	private Long uimulti_config_id;

	private String orgcodecert;

	private String bill_no;

	private String bill_name;

	private Long phid_app;

	private Long app_status;

	private String app_dt;

	private Long phid_bank;


}
