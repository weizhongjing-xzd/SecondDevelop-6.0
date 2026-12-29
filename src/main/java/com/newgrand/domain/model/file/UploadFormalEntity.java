package com.newgrand.domain.model.file;

import lombok.Data;

import java.io.Serializable;

@Data
public class UploadFormalEntity implements Serializable {

    private static final long serialVersionUID = 5556385094038661808L;

    /**
     * 业务表
     */
    private String asrTable;

    /**
     * 业务单据编码
     */
    private String asrCode;

    /**
     * 上传人编号
     */
    private String asrFill;

    /**
     * 上传人名称
     */
    private String asrFillName;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件md5
     */
    private String fileMd5;

    /**
     * 文件fid
     */
    private String asrFid;

    /**
     * 文件大小
     */
    private Long asrSize;

    /**
     * 审批后附件标识,可传空
     */
    private String approved;

    /**
     * 当前文件块号
     */
    private Integer seq;

}
