package com.newgrand.service;

/**
 * 员工类型编码转 hr3_epm_type.phid
 */
public interface Hr3EpmTypeResolver {

    String resolvePhidByCode(String typeCode);
}