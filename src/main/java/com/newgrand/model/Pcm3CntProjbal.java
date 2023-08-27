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
 * @Data: 2023/8/15 18:06
 * @Description: TODO
 */
@Data
@TableName("pcm3_cnt_projbal")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pcm3CntProjbal implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("bill_no")
    private String billNo;

    @TableField("phid_pc")
    private String phidPc;


    @TableField("phid_ocode")
    private String phidOcode;

    @TableField("phid_cnt")
    private String phidCnt;

    @TableField("phid_sen_comp")
    private String phidSenComp;

    @TableField("phid_rec_comp")
    private String phidRecComp;

    @TableField("phid_cnttype")
    private String phidCnttype;


    @TableField("user_push_eas_flag")
    private String userPushEasFlag;

    @TableField("user_push_eas_time")
    private String userPushEasTime;

    @TableField("user_eas_id")
    private String userEasId;

}
