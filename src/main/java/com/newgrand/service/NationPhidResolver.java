package com.newgrand.service;

/**
 * 交工 nationalityText → i8 nation 表 phid（按 nat_name 匹配）
 */
public interface NationPhidResolver {

    /**
     * @param nationalityText 交工国籍文案，如「亚洲-中华人民共和国」
     * @return 匹配到的 nation.phid，无匹配则空字符串
     */
    String resolvePhidOrEmpty(String nationalityText);
}