package com.newgrand.domain.model;

import com.newgrand.domain.dbo.PFormPurchaseOrderDEntity;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PurchaseOrderModel {

    private Long phid;

    private String bill_no;

    private Long is_wf;

    private Long asr_flg;

    private Date bill_dt;

    private Long fillpsn;

    private Long ischeck;

    private Long checkpsn;

    private Date check_dt;

    private Long pc;

    private Long ocode;

    private String title;

    private Long da_flg;

    private String code;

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

    private Long phid_schemeid;

    private String imp_info;

    private Long phid_cycle;

    private Long printcount;

    private String u_spa_code;

    private String u_business_type;

    private String u_order_source;

    private String u_procurement_method;

    private String u_source_type;

    private String u_outlet;

    private String u_framework_agreements;

    private String u_entrepot_trade;

    private String u_quote_currency;

    private String u_currency;

    private Long u_exchange_rate;

    private Long u_purchasing_group;

    private Long u_purchasing_group1;

    private String u_international_terms;

    private String u_pc_attribution;

    private Long u_orders_amount;

    private String u_international_conditions;

    private Long u_company;

    private String u_country;

    private String u_procurement_hosting;

    private String u_tel;

    private String u_mailbox;

    private String u_delivery_manager;

    private String u_tel1;

    private String u_mailbox1;

    private String u_vendor_code;

    private String u_vendor_name;

    private String u_business_contacts;

    private String u_tel2;

    private String u_mailbox2;

    private String u_overseas;

    private List<PFormPurchaseOrderDEntity> details;
}
