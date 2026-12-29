package com.newgrand.domain.model.ng3;

import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.net.URLEncoder;

public class SaveDataEntity implements Serializable {
    public interface Default{
    }

    /*string asr_guid, string asr_code, string asr_table, string asr_attach_table, string asr_name, string asr_fill
    , string asr_fillname, string asr_dbconn, byte[] asr_data, string approved, string containerid*/
    /**
     * 打开附件控件时分配的操作guid
     */
    /*@NotBlank(message = "会话guid不能为空", groups = Default.class)
    @NotNull(message = "会话guid不能为空", groups = Default.class)
    private String asrSessionGuid;*/

    /**
     * 附件表名
     */
    @NotBlank(message = "业务附件表不能为空", groups = Default.class)
    @NotNull(message = "业务附件表不能为空", groups = Default.class)
    private String asrAttachTable;

    /**
     * 业务表
     */
    @NotBlank(message = "业务表不能为空", groups = Default.class)
    @NotNull(message = "业务表不能为空", groups = Default.class)
    private String asrTable;

    /**
     * 业务单据编码
     */
    @NotBlank(message = "业务编码不能为空", groups = Default.class)
    @NotNull(message = "业务编码不能为空", groups = Default.class)
    private String asrCode;

    /**
     * 附件表asr_fid字段值
     */
    /*private String asrFid;*/

    /**
     * 上传人编号
     */
    @NotBlank(message = "上传人编码不能为空", groups = Default.class)
    @NotNull(message = "上传人编码不能为空", groups = Default.class)
    private String asrFill;

    /**
     * 上传人名称
     */
    @NotBlank(message = "上传人名称不能为空", groups = Default.class)
    @NotNull(message = "上传人名称不能为空", groups = Default.class)
    private String asrFillName;

    /**
     * 文件名
     */
    @NotBlank(message = "文件名不能为空", groups = Default.class)
    @NotNull(message = "文件名不能为空", groups = Default.class)
    private String fileName;

    /**
     * 文件二进制
     */
//    @ByteArrayValidator(message = "文件二进制不能为空", groups = Default.class)
    private byte[] asrData;

    /**
     * 文件二进制base64串 调用saveDataByBase64方法时使用
     */
    private String base64File;

    /**
     * 审批后附件标识,可传空
     */
    private String approved;

    /**
     * 容器id,可传空
     */
    private String containerId;

    /**
     * 数据库配置的标识值,传账套号如0001,不带NG
     */
    @NotBlank(message = "数据库token不能为空", groups = Default.class)
    @NotNull(message = "数据库token不能为空", groups = Default.class)
    private String dbToken;

/*    public String getAsrSessionGuid() {
        return asrSessionGuid;
    }

    public void setAsrSessionGuid(String asrSessionGuid) {
        this.asrSessionGuid = asrSessionGuid;
    }*/

    public String getAsrAttachTable() {
        return asrAttachTable;
    }

    public void setAsrAttachTable(String asrAttachTable) {
        this.asrAttachTable = asrAttachTable;
    }

    public String getAsrTable() {
        return asrTable;
    }

    public void setAsrTable(String asrTable) {
        this.asrTable = asrTable;
    }

    public String getAsrCode() {
        return asrCode;
    }

    public void setAsrCode(String asrCode) {
        this.asrCode = asrCode;
    }

    /*public String getAsrFid() { return asrFid; }

    public void setAsrFid(String asrFid) { this.asrFid = asrFid; }*/

    public String getAsrFill() {
        return asrFill;
    }

    public void setAsrFill(String asrFill) {
        try
        {
            if(StringUtils.isNotBlank(asrFill)) {
                this.asrFill = URLEncoder.encode(asrFill, "UTF-8");
            }
            else {
                this.asrFill = "";
            }
        }
        catch (Exception e)
        {
        }
    }

    public String getAsrFillName() {
        return asrFillName;
    }

    public void setAsrFillName(String asrFillName) {
        try
        {
            if(StringUtils.isNotBlank(asrFillName)) {
                this.asrFillName = URLEncoder.encode(asrFillName, "UTF-8");
            }
            else {
                this.asrFillName = "";
            }
        }
        catch (Exception e)
        {
        }
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        try
        {
            if(StringUtils.isNotBlank(fileName)) {
                this.fileName = URLEncoder.encode(fileName, "UTF-8");
            }
            else {
                this.fileName = "";
            }
        }
        catch (Exception e)
        {
        }
    }

    public byte[] getAsrData() {
        return asrData;
    }

    public void setAsrData(byte[] asrData) {
        this.asrData = asrData;
    }

    public String getBase64File() {
        return base64File;
    }

    public void setBase64File(String base64File) {
        this.base64File = base64File;
    }

    public String getApproved() {
        return approved;
    }

    public void setApproved(String approved) {
        this.approved = approved;
    }

    public String getContainerId() {
        return containerId;
    }

    public void setContainerId(String containerId) {
        this.containerId = containerId;
    }

    public String getDbToken() {
        return dbToken;
    }

    public void setDbToken(String dbToken) {
        this.dbToken = dbToken;
    }
}
