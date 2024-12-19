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
public class I8FileInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String phid;
    private String asr_code;
    private String asr_table;
    private String asr_attach_table;
    private String asr_filename;
}
