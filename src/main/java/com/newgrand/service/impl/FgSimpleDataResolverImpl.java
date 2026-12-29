package com.newgrand.service.impl;

import com.newgrand.service.FgSimpleDataResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FgSimpleDataResolverImpl implements FgSimpleDataResolver {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public String resolvePhidOrEmpty(String cType, String cName) {
        if (StringUtils.isAnyBlank(cType, cName)) {
            return "";
        }
        List<String> phids = jdbcTemplate.queryForList(
                "select phid from fg_simple_data where c_type = ? and c_name = ? "
                        + "and (cancel_flg is null or cancel_flg = 0) limit 1",
                String.class,
                cType.trim(),
                cName.trim());
        if (phids.isEmpty()) {
            log.debug("[fg_simple_data] 未匹配 c_type={}, c_name={}", cType, cName);
            return "";
        }
        return phids.get(0);
    }
}