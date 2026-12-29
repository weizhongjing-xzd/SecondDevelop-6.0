package com.newgrand.service;

/**
 * 组织/部门编码（ocode）转 fg_orglist.phid
 */
public interface FgOrglistResolver {

    String resolvePhidByOcode(String ocode);

    String resolvePhidByOcode(String ocode, String label);
}