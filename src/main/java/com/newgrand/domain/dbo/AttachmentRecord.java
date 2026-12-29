package com.newgrand.domain.dbo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("attachment_record")
public class AttachmentRecord {

    @TableId
    private String phid;

    private String asr_fid;

    private String asr_code;

    private String asr_table;

    private String asr_name;

    private String asr_fill;

    private String asr_fillname;

    private String bustypecode;
}
