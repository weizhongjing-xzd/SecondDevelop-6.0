package com.newgrand.service;

import com.alibaba.fastjson.JSONObject;

/**
 * 单人员落库（事务边界）
 */
public interface JgWiseHrEmpDbWriter {

    String writeNewEmployee(JSONObject person, String jtUserId);

    /**
     * 已存在人员：仅更新交工映射字段（与新增写入列一致），子表先删后按子接口重插。
     */
    String updateExistingEmployee(String mainPhid, JSONObject person, String jtUserId);
}