package com.newgrand.domain.model;

import lombok.Data;

import java.util.List;

@Data
public class ESBCustomerRetModel {
    private String filter;
    private int pageNo;
    private int pageSize;
    private int totalCount;
    private Boolean lastPage;
    private List<EtonCustomer> rows;
}
