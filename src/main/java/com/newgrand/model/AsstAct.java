package com.newgrand.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/11 15:02
 * @Description: TODO
 */
@Getter
@Setter
public class AsstAct implements Serializable {
    private static final long serialVersionUID = 1L;
    private String asstActType;
    private String asstActNumber;
    private String asstActName;
}
