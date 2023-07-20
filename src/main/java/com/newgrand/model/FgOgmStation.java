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
 * @Data: 2023/7/12 13:41
 * @Description: TODO
 */
@Data
@TableName("fg_ogm_station")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FgOgmStation implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("cno")
    private String cno;

    @TableField("pcode")
    private String pcode;

    @TableField("cname")
    private String cname;

    @TableField("positioncode")
    private String positioncode;

    @TableField("cboo")
    private String cboo;

    @TableField("enableflg")
    private String enableflg;

    @TableField("c_status")
    private String cStatus;

    @TableField("user_isrespposition")
    private String userIsrespposition;

}
