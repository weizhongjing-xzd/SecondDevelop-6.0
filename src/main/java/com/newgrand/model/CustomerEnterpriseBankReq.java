package com.newgrand.model;

import javax.validation.constraints.NotBlank;
import java.util.Date;

public class CustomerEnterpriseBankReq{
    //企业名称
    @NotBlank(message = "名称不能为空")
    private String name;
    //统一社信代码；行政组织机构:行政机构代码;
    @NotBlank(message = "信用代码/身份证不能为空")
    private String creditCode;
    //银行类别
    private String bankCategory;
    //开户银行
    private String bankDeposit;
    //开户银行账号
    private String bankCode;
    //开户银行户名
    private String bankManName;
    //联行号
    private String InterbankNo;
    //开户行省份
    private String bankProvince;
    //开户行地区
    private String bankRegion;
    //账户性质 0=公司，1=个人
    private String accountType;
    //账户状态 0=正常，1=冻结，2=部分冻结，3=销户
    private String accountStatus;
    //账户启用状态 1=未启用，2=已启用，3=已停用
    private String accountEnableStatus;
    //系统来源 初始化导入-00、日常新中大录入-01、新点-02、NCC-新点
    @NotBlank(message = "系统来源不能为空")
    private String source;
    //创建时间
    private Date createTime = new Date();
    //修改时间
    private Date updateTime;


    public @NotBlank(message = "名称不能为空") String getName() {
        return name;
    }

    public void setName(@NotBlank(message = "名称不能为空") String name) {
        this.name = name;
    }

    public @NotBlank(message = "信用代码/身份证不能为空") String getCreditCode() {
        return creditCode;
    }

    public void setCreditCode(@NotBlank(message = "信用代码/身份证不能为空") String creditCode) {
        this.creditCode = creditCode;
    }

    public String getBankCategory() {
        return bankCategory;
    }

    public void setBankCategory(String bankCategory) {
        this.bankCategory = bankCategory;
    }

    public String getBankDeposit() {
        return bankDeposit;
    }

    public void setBankDeposit(String bankDeposit) {
        this.bankDeposit = bankDeposit;
    }

    public String getBankCode() {
        return bankCode;
    }

    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }

    public String getBankManName() {
        return bankManName;
    }

    public void setBankManName(String bankManName) {
        this.bankManName = bankManName;
    }

    public String getInterbankNo() {
        return InterbankNo;
    }

    public void setInterbankNo(String interbankNo) {
        InterbankNo = interbankNo;
    }

    public String getBankProvince() {
        return bankProvince;
    }

    public void setBankProvince(String bankProvince) {
        this.bankProvince = bankProvince;
    }

    public String getBankRegion() {
        return bankRegion;
    }

    public void setBankRegion(String bankRegion) {
        this.bankRegion = bankRegion;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public String getAccountEnableStatus() {
        return accountEnableStatus;
    }

    public void setAccountEnableStatus(String accountEnableStatus) {
        this.accountEnableStatus = accountEnableStatus;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
