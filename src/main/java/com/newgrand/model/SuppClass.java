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
 * @Data: 2023/5/8 19:21
 * @Description: TODO
 */
@Data
@TableName("suppclass")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuppClass  implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("suppclass")
    private String suppclass;

    @TableField("sname")
    private String sname;
}
