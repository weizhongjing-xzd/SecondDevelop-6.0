package com.newgrand.service;

/**
 * 调用 CGI 1.1 获取交工合同类型分组
 */
public interface JgContractTypeResolver {

    /**
     * 调 1.1，在返回的 data[].typeList[].code 中匹配 {@code typeDataCode}，取同级 data[].groupCode 作为 typeGroupCode。
     *
     * @param typeDataCode 主数据合同类型编码（与 typeList.code 相等）
     * @throws RuntimeException 接口失败、data 为空或未匹配到 code
     */
    String resolveGroupCodeByTypeDataCode(String typeDataCode);
}