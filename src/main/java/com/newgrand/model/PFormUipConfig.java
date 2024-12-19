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
 * @Data: 2023/8/9 21:30
 * @Description: TODO
 */
@Data
@TableName("p_form_uip_config")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PFormUipConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("u_uid")
    private String uUid;

    @TableField("u_mainsql")
    private String uMainsql;

    @TableField("u_detailsql")
    private String uDetailsql;

    @TableField("u_detailsql1")
    private String uDetailsql1;

    @TableField("u_detailsql2")
    private String uDetailsql2;

    @TableField("u_detailsql3")
    private String uDetailsql3;

    @TableField("u_tabname")
    private String uTabname;

    @TableField("u_url")
    private String u_url;

}
