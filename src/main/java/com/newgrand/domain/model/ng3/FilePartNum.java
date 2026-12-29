package com.newgrand.domain.model.ng3;


import lombok.Data;

import java.io.Serializable;

@Data
public class FilePartNum implements Serializable {

    private String asrFid;

    private Integer blockNum;

    private int asrSeq;

    private byte[] bytes;

    private int length;

}
