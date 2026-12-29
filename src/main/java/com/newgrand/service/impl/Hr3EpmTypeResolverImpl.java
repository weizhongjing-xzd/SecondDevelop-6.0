package com.newgrand.service.impl;

import com.newgrand.service.Hr3EpmTypeResolver;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class Hr3EpmTypeResolverImpl implements Hr3EpmTypeResolver {

    private final JdbcTemplate jdbcTemplate;

    /**
     * hr3_epm_type 中存放类型编码的列名，默认 c_no
     */
    @Value("${i8.hr.emp-type-code-column:c_no}")
    private String empTypeCodeColumn;

    @Override
    public String resolvePhidByCode(String typeCode) {
        if (StringUtils.isBlank(typeCode)) {
            throw new RuntimeException("员工类型编码不能为空");
        }
        String column = empTypeCodeColumn.trim();
        String sql = "select phid from hr3_epm_type where " + column + " = ? limit 1";
        List<String> phids = jdbcTemplate.queryForList(sql, String.class, typeCode.trim());
        if (phids.isEmpty()) {
            throw new RuntimeException("员工类型编码不存在：" + typeCode + "（表 hr3_epm_type." + column + "）");
        }
        return phids.get(0);
    }
}