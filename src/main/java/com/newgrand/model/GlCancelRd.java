package com.newgrand.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/17 14:18
 * @Description: 冲红凭证
 */
@Data
@TableName("gl_cancel_rd")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlCancelRd implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId("id")
    private String id;

    @TableField("bill_type")
    private String billType;

    @TableField("chongh_pzh")
    private String chonghPzh;

    @TableField("chongh_pzlx")
    private String chonghPzlx;

    @TableField(value = "chongh_date")
    private Date chonghDate;

    @TableField("orig_pzh")
    private String origPzh;

    @TableField("rd_date")
    private Date rdDate;
}
