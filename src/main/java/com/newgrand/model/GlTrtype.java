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
 * @Data: 2023/4/9 20:02
 * @Description: TODO
 */
@Data
@TableName("gl_trtype")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GlTrtype implements Serializable {

    private static final long serialVersionUID = 1L;
    @TableId("type_code")
    private String typeCode;

    @TableField("type_name")
    private String typeName;
}
