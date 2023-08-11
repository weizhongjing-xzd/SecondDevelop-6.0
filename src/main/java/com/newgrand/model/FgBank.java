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
 * @Data: 2023/8/10 22:17
 * @Description: TODO
 */
@Data
@TableName("fg_bank")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FgBank implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("bankno")
    private String bankno;

    @TableField("bankname")
    private String bankname;
}
