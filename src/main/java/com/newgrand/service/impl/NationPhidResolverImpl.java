package com.newgrand.service.impl;

import com.newgrand.service.NationPhidResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NationPhidResolverImpl implements NationPhidResolver {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public String resolvePhidOrEmpty(String nationalityText) {
        String text = StringUtils.trimToEmpty(nationalityText);
        if (text.length() < 2) {
            return "";
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select phid, nat_name from nation where nat_name is not null and trim(nat_name) <> ''");
        String bestPhid = "";
        int bestNatNameLen = 0;
        for (Map<String, Object> row : rows) {
            String natName = StringUtils.trimToEmpty(String.valueOf(row.get("nat_name")));
            if (natName.length() < 2) {
                continue;
            }
            if (!text.contains(natName)) {
                continue;
            }
            Object phidObj = row.get("phid");
            if (phidObj == null) {
                continue;
            }
            String phid = StringUtils.trimToEmpty(String.valueOf(phidObj));
            if (phid.isEmpty()) {
                continue;
            }
            if (natName.length() > bestNatNameLen) {
                bestNatNameLen = natName.length();
                bestPhid = phid;
            }
        }
        if (StringUtils.isBlank(bestPhid)) {
            log.debug("[nation] 未匹配 nationalityText={}", text);
        } else {
            log.debug("[nation] 匹配 nationalityText={} -> phid={}, nat_nameLen={}", text, bestPhid, bestNatNameLen);
        }
        return bestPhid;
    }
}