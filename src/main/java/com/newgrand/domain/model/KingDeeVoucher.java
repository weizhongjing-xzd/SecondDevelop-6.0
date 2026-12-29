package com.newgrand.domain.model;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class KingDeeVoucher {

    private String id;
    private String org_number;
    private String booktype_number;
    private String period_number;
    private String billno;
    private String billstatus;
    private String vouchertype_number;
    private String vdescription;
    private String bizdate;
    private String bookeddate;
    private String description;
    private Integer attachment;
    private String creator_number;
    private String createtime;
    private String submitter_number;
    private String cico_srcsystem_number;
    private String cico_sourcebillno;
    private List<Entry> entries;
    private List<CicoVoucherAttchentry> cicoVoucherAttchentry;


    @Data
    public static class Entry {
        private String entrydc;
        private BigDecimal debitori;
        private BigDecimal creditori;
        private BigDecimal localrate;
        private BigDecimal debitlocal;
        private BigDecimal creditlocal;
        private BigDecimal price;
        private String edescription;
        private BigDecimal quantity;
        private BigDecimal maincfamount;
        private BigDecimal suppcfamount;
        private String maincfassgrp;
        private String expiredate;
        private String businessnum;
        private String id;
        private String currency_number;
        private String measureunit_number;
        private String maincfitem_number;
        private String suppcfitem_number;
        private String account_number;
        private JSONObject assgrp;
    }

    @Data
    public static class CicoVoucherAttchentry {
        private String id;
        private Integer seq;
        private String cicoAttachmenttype;
        private String cicoAttachmentname;
        private String cicoAttachmenturl;
        private Boolean cicoAttachmentsynflag;
    }



}