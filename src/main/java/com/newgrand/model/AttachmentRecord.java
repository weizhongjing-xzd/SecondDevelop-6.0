package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Author: zhanglixin
 * @Data: 2024/8/19 23:40
 * @Description: TODO
 */
@Data
@TableName("attachment_record")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("asr_code")
    private String asrCode;

    @TableField("asr_table")
    private String asrTable;

    @TableField("asr_attach_table")
    private String asrAttachTable;

    @TableField("asr_name")
    private String asrName;

//    @TableField("cobject")
//    private String cobject;

}
