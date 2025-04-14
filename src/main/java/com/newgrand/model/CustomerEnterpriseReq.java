package com.newgrand.model;

import javax.validation.constraints.NotBlank;

public class CustomerEnterpriseReq extends CommonData {

    //编号
    private String code;
    //企业名称
    @NotBlank(message = "名称不能为空")
    private String name;
    //统一社信代码；行政组织机构:行政机构代码;
    @NotBlank(message = "信用代码/身份证不能为空")
    private String creditCode;
    //法人代表
    private String represent;
    //所在国家 中国：zh-CN
    private String country;
    //所在省份
    private String province;
    //所在地市
    private String city;
    //注册详细地址
    private String detail;
    //联系人
    private String linkMan;
    //联系电话
    private String linkPhone;
    //联系地址
    private String linkAddress;
    //税务登记纳税人名称
    private String taxpayerName;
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
    //供应商状态 1=未启用，2=已启用，3=已停用，默认2
    private String supplierStatus;
    //所属组织
    private String belongOrg;
    //账户性质 0=公司，1=个人
    private String accountType;
    //账户状态 0=正常，1=冻结，2=部分冻结，3=销户
    private String accountStatus;
    //账户启用状态 1=未启用，2=已启用，3=已停用
    private String accountEnableStatus;
    //账户启用状态 1=未启用，2=已启用，3=已停用


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreditCode() {
        return creditCode;
    }

    public void setCreditCode(String creditCode) {
        this.creditCode = creditCode;
    }

    public String getRepresent() {
        return represent;
    }

    public void setRepresent(String represent) {
        this.represent = represent;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getLinkMan() {
        return linkMan;
    }

    public void setLinkMan(String linkMan) {
        this.linkMan = linkMan;
    }

    public String getLinkPhone() {
        return linkPhone;
    }

    public void setLinkPhone(String linkPhone) {
        this.linkPhone = linkPhone;
    }

    public String getLinkAddress() {
        return linkAddress;
    }

    public void setLinkAddress(String linkAddress) {
        this.linkAddress = linkAddress;
    }

    public String getTaxpayerName() {
        return taxpayerName;
    }

    public void setTaxpayerName(String taxpayerName) {
        this.taxpayerName = taxpayerName;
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

    public String getSupplierStatus() {
        return supplierStatus;
    }

    public void setSupplierStatus(String supplierStatus) {
        this.supplierStatus = supplierStatus;
    }

    public String getBelongOrg() {
        return belongOrg;
    }

    public void setBelongOrg(String belongOrg) {
        this.belongOrg = belongOrg;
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
}
