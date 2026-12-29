package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import org.apache.ibatis.type.SqlTimestampTypeHandler;
import lombok.Data;

@Data
@TableName("attachment_record")
public class AttachmentRecord {

    @TableId
    private String phid;

    @TableField("asr_name")
    private String asrName;

    @TableField("asr_fill")
    private String asrFill;

    @TableField("asr_table")
    private String asrTable;

    @TableField("asr_fillname")
    private String asrFillname;

    @TableField(value = "asr_filldt")
    private String asrFilldt;

    @TableField("asr_attach_table")
    private String asrAttachTable;

    @TableField("asr_code")
    private String asrCode;


}
