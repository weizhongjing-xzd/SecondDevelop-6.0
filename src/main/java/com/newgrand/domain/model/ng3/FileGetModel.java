package com.newgrand.domain.model.ng3;

import lombok.Data;

@Data
public class FileGetModel {


    //说明 附件获取参数方式
    //第一种：asrCode、asrTable、fileName 为一组参数，如果传则必填
    //第二种：asrFid 也可单独传获取附件
    //第三种：phid 也可单独传获取附件

    /**
     * 业务单据编码
     */
    private String asrCode;

    /**
     * 业务单据表名
     */
    private String asrTable;

    /**
     * 附件名称
     */
    private String fileName;

    /**
     * attachment_record表 asr_fid 唯一
     */
    private String asrFid;

    /**
     * attachment_record表 phid 唯一
     */
    private String phid;
}
