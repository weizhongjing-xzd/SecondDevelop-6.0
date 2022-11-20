package com.newgrand.domain.dbo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @author zbs
 * @date 2022-11-18 17:36:49
 */
@Data
@TableName("FG_ORGLIST")
public class FgOrglistEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	@TableId
	private Long phid;

	private Long parent_orgid;

	private String ocode;

	private String oname;

	private String foreign_fn;

	private String foreign_ab;

	private String bopomofo;

	private String codevalue;

	private String orgindex;

	private String ifcorp;

	private String iflogin;

	private String isactive;

	private String eb_dt;

	private String ee_dt;

	private String closeorgdt;

	private String otax;

	private String oaddr;

	private String ozip;

	private String otel;

	private String ofax;

	private String oemail;

	private String omemo;

	private String oowner;

	private String ocfo;

	private String ocbo;

	private String ocio;

	private String orgtype;

	private String stationcode;

	private String empcode;

	private String enterprise_no;

	private Long tradetypeid;

	private Long relproject;

	private String gfi_import;

	private String pr_status;

	private String issalary;

	private String enableflg;

	private String isnfcshow;

	private String is_ratepay;

	private String is_taxorg;

	private String isstat;

	private String isend;

	private Long creator;

	private Long editor;

	private String ng_insert_dt;

	private String ng_update_dt;

	private Long ng_record_ver;

	private Long cur_orgid;

	private String orgattribute;

	private String org_xc;

	private String org_bs;

	private String org_ks;

	private Long creditnum;

	private String org_xmz;

	private String iswechat;

	private Long wechatid;

	private String iscolleague;

	private String csapricecode;

	private Long parent_phid;

	private String isorg;

	private Long belongdept;

	private String system_orgtype;

	private Long orgnatura;

	private String isgroup;

	private String dingtalkid;

	private Long isshare;

	private String user_zsjbm;

	private String deptattr;

	private Long orgowner;

	private Long belocuid;

	private Long finance_check;

	private Long check_dept;

	private Long dataflag;

	private Long user_22;

	private Long user_11;

	private Long user_33;

	private Long isinner;

	private Long financer;

	private Long accounter;

	private String sercode;

	private String dwcode;

	private Long relorg_id;

	private Long fcnatural;


}
