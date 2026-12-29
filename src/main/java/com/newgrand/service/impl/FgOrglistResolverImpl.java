package com.newgrand.service.impl;

import com.newgrand.service.FgOrglistResolver;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FgOrglistResolverImpl implements FgOrglistResolver {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public String resolvePhidByOcode(String ocode) {
        return resolvePhidByOcode(ocode, "组织/部门");
    }

    @Override
    public String resolvePhidByOcode(String ocode, String label) {
        if (StringUtils.isBlank(ocode)) {
            throw new RuntimeException(label + "编码 ocode 不能为空");
        }
        List<String> phids = jdbcTemplate.queryForList(
                "select phid from fg_orglist where ocode = ? limit 1",
                String.class,
                ocode.trim());
        if (phids.isEmpty()) {
            throw new RuntimeException(label + "编码不存在：" + ocode + "（表 fg_orglist.ocode）");
        }
        return phids.get(0);
    }
}