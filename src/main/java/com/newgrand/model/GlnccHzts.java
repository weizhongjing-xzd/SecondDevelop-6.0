package com.newgrand.model;


import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlnccHzts {

    @TableField("phid")
    private Long phid;

    @TableField("bill_no")
    private String bill_no;

    @TableField("bill_name")
    private String bill_name;

    @TableField("creator")
    private Long creator;

    @TableField("user_jkbs")
    private String user_jkbs;

    @TableField("u_url")
    private String u_url;

    @TableField("bdm")
    private String bdm;
}
