package com.newgrand.domain.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class EtonEnt {
    private String id;
    private String number;
    private String name;
    private String createorg_name;
    private String group_number;
    private String group_name;
}
