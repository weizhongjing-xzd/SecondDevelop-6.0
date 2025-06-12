package com.newgrand.model;


import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

public class CommonData implements Serializable {

    private static final long serialVersionUID = 1L;
    //接入主体类型  企业-10  个人-20
    @NotBlank(message = "主体类型不能为空")
    private String type;
    //charSet 1:UTF-8
    //private String charSet = "UTF-8";
    //签名类型 1：sha1 with rsa1024 （推荐） 2：SM2 方式
    //private Integer signType = 1;
    //签名字符串
    //private String signMsg;
    //系统来源 初始化导入-00、日常新中大录入-01、新点-02、NCC-新点
    @NotBlank(message = "系统来源不能为空")
    private String source;
    @NotBlank(message = "附件")
    private String attachment;
    //创建时间
    private Date createTime = new Date();
    //修改时间
    private Date updateTime;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

//    public String getSignMsg() {
//        return signMsg;
//    }
//
//    public void setSignMsg(String signMsg) {
//        this.signMsg = signMsg;
//    }
//
//    public String getCharSet() {
//        return charSet;
//    }
//
//    public void setCharSet(String charSet) {
//        this.charSet = charSet;
//    }


    public @NotBlank(message = "附件") String getAttachment() {
        return attachment;
    }

    public void setAttachment(@NotBlank(message = "附件") String attachment) {
        this.attachment = attachment;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}

