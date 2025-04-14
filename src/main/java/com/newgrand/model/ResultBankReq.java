package com.newgrand.model;


import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

public class ResultBankReq {

    //charSet 1:UTF-8
//    private String charSet = "UTF-8";
    //签名类型 1：sha1 with rsa1024 （推荐） 2：SM2 方式
    //private Integer signType = 1;
    //签名字符串
    @NotBlank(message = "签名不能为空")
    private String signMsg;
    //数据数量
    @NotNull(message = "数据量不能为空")
    private Integer totalCount;
    //数据发送时间
    @NotNull(message = "传入时间不能为空")
    private String sendOrgDate;
    //数据
    @NotEmpty(message = "客商详情不能为空")
    private List<CustomerEnterpriseBankReq> customerEnterpriseBankReqList;

//    public String getCharSet() {
//        return charSet;
//    }
//
//    public void setCharSet(String charSet) {
//        this.charSet = charSet;
//    }

    public @NotBlank(message = "签名不能为空") String getSignMsg() {
        return signMsg;
    }

    public void setSignMsg(@NotBlank(message = "签名不能为空") String signMsg) {
        this.signMsg = signMsg;
    }

    public @NotNull(message = "数据量不能为空") Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(@NotNull(message = "数据量不能为空") Integer totalCount) {
        this.totalCount = totalCount;
    }

    public @NotNull(message = "传入时间不能为空") String getSendOrgDate() {
        return sendOrgDate;
    }

    public void setSendOrgDate(@NotNull(message = "传入时间不能为空") String sendOrgDate) {
        this.sendOrgDate = sendOrgDate;
    }

    public @NotEmpty(message = "客商详情不能为空") List<CustomerEnterpriseBankReq> getCustomerEnterpriseBankReqList() {
        return customerEnterpriseBankReqList;
    }

    public void setCustomerEnterpriseBankReqList(@NotEmpty(message = "客商详情不能为空") List<CustomerEnterpriseBankReq> customerEnterpriseBankReqList) {
        this.customerEnterpriseBankReqList = customerEnterpriseBankReqList;
    }
}