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
 * @Data: 2023/4/24 17:31
 * @Description: TODO
 */
@Data
@TableName("p_form_ssoconfig")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PFormSSOConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("u_ssoid")
    private String uSSoid;

    @TableField("u_ssourl")
    private String uSSourl;
}
