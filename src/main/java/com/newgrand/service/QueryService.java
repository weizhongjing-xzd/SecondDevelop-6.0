package com.newgrand.service;


import com.newgrand.model.QueryModel;
import com.newgrand.model.QueryResModel;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/9/7 13:23
 */
public interface QueryService {

    QueryResModel queryData(String type, QueryModel queryModel);
}
