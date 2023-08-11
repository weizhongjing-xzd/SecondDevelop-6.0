package com.newgrand.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Author: zhanglixin
 * @Data: 2023/5/18 13:33
 * @Description: TODO
 */
@Getter
@Setter
public class I8CodeToNcCode implements Serializable {
    private static final long serialVersionUID = 1L;

    private String i8code;
    private String nccTypeCode;
    private String TypeValue;
}
