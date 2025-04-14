package com.newgrand.model;


import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class QueryReq {

    //签名字符串
    @NotBlank(message = "签名不能为空")
    private String signMsg;
    //开始时间
    @NotBlank(message = "开始时间不能为空")
    private String startDate;
    //结束时间
    @NotBlank(message = "结束时间不能为空")
    private String endDate;
    //商户号
    @NotBlank(message = "商户号不能为空")
    private String merchantNo;
    //数据发送时间
    @NotNull(message = "传入时间不能为空")
    private String sendOrgDate;
    //名称或者统一性用代码或者身份证
    private String keyWords;

    public String getSignMsg() {
        return signMsg;
    }

    public void setSignMsg(String signMsg) {
        this.signMsg = signMsg;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getMerchantNo() {
        return merchantNo;
    }

    public void setMerchantNo(String merchantNo) {
        this.merchantNo = merchantNo;
    }

    public String getSendOrgDate() {
        return sendOrgDate;
    }

    public void setSendOrgDate(String sendOrgDate) {
        this.sendOrgDate = sendOrgDate;
    }

    public String getKeyWords() {
        return keyWords;
    }

    public void setKeyWords(String keyWords) {
        this.keyWords = keyWords;
    }
}

