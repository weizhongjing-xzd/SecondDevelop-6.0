package com.newgrand.service;

/**
 * 为 HR 直写库等场景分配 phid（雪花算法，表名仅用于日志）
 */
public interface I8PhidAllocator {

    String allocateOne(String tableName);
}