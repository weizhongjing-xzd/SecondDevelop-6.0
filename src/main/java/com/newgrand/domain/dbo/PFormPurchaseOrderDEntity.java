package com.newgrand.domain.dbo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @author zbs
 * @date 2022-11-20 15:24:58
 */
@Data
@TableName("P_FORM_PURCHASE_ORDER_D")
public class PFormPurchaseOrderDEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	@TableId
	private Long phid;

	private Long m_code;

	private Long lineid;

	private String code;

	private String rel_key1;

	private Long pc;

	private Long asr_flg;

	private String asr_guid;

	private String imp_info;

	private Long creator;

	private Long editor;

	private Date ng_insert_dt;

	private Date ng_update_dt;

	private Long ng_record_ver;

	private Long cur_orgid;

	private Long ng_phid_org;

	private Long ng_phid_cu;

	private Long ng_phid_bp;

	private Long ng_phid_original;

	private Long ng_orgid_original;

	private Long ng_phid_ui_scheme;

	private String ng_sv_search_key;

	private String ng_sd_search_key;

	private Long ng_share_sign;

	private String u_delete;

	private String u_item_code;

	private String u_item_description;

	private String u_item_group_code;

	private String u_item_group_name;

	private String u_exclusive;

	private String u_emergency;

	private String u_procurement_method;

	private Long u_purchasing_organization;

	private String u_remark;

	private String u_remark1;

	private Long u_demand_quantity;

	private Long u_unit;

	private Date u_delivery_date;

	private String u_host_brand;

	private Long u_company_inventory;

	private Long u_estimated_unit_price;

	private Long u_company_unit_price;

	private Long u_company_source_code;

	private String u_pc_code;

	private Long u_pc;

	private String u_pc_attribution;

	private String u_purchaseplace;

	private String u_cost_center;

	private String u_cost_center_description;

	private String u_subjects;

	private String u_asset_code;

	private String u_asset_description;

	private Long u_reporting_department;

	private Long u_submitter;

	private Long u_agency_department;

	private String u_produc_use;

	private String u_overseas_code;

	private String u_ariba;

	private String u_submitter_tel;

	private String u_airlift;

	private String u_place_delivery;

	private String u_marketplace_items;

	private String u_customs;

	private String u_push_status;


}
