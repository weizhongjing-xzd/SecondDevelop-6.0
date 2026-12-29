package com.newgrand.service;

/**
 * fg_simple_data 文本 → phid，查不到返回空串
 */
public interface FgSimpleDataResolver {

    String resolvePhidOrEmpty(String cType, String cName);
}