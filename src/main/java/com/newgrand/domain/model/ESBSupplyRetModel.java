package com.newgrand.domain.model;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.List;

@Data
public class ESBSupplyRetModel {
    private String filter;
    private int pageNo;
    private int pageSize;
    private int totalCount;
    private Boolean lastPage;
    private List<EtonSupply> rows;
}
