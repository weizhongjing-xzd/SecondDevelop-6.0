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
 * @Data: 2023/9/27 17:38
 * @Description: TODO
 */
@Data
@TableName("pcm3_cnt_projbal_d")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pcm3CntProjbalD  implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId("phid")
    private String phid;

    @TableField("pphid")
    private String pphid;

    @TableField("user_yszt")
    private String userYszt;

    @TableField("user_ysxm")
    private String userYsxm;

    @TableField("user_yskm")
    private String userYskm;

    @TableField("user_ysyss")
    private String userYsyss;

    @TableField("user_yssjs")
    private String userYssjs;

    @TableField("user_ysye")
    private String userYsye;
}
