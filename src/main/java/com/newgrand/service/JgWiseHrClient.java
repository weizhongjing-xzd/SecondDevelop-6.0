package com.newgrand.service;

import com.alibaba.fastjson.JSONArray;

/**
 * 交工 Wise-HR HTTP 客户端
 */
public interface JgWiseHrClient {

    /**
     * 分页查询人员基本信息，返回 data 数组（可能为空）
     */
    JSONArray fetchPersonInfoPage(int pageNumber, int pageSize);

    /**
     * 按人员拉取某接口全部分页数据
     */
    JSONArray fetchAllByJtUserId(String apiPath, String jtUserId);
}