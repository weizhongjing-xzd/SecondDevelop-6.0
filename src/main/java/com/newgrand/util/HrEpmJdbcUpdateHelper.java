package com.newgrand.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HrEpmJdbcUpdateHelper {

    private HrEpmJdbcUpdateHelper() {
    }

    /**
     * 仅更新 columns 中非空字段；不写 phid / 条件列。
     */
    public static int update(JdbcTemplate jdbcTemplate, String tableName, String whereColumn, Object whereValue,
                             Map<String, Object> columns) {
        Map<String, Object> filtered = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : columns.entrySet()) {
            if ("phid".equalsIgnoreCase(e.getKey()) || whereColumn.equalsIgnoreCase(e.getKey())) {
                continue;
            }
            if (e.getValue() == null) {
                continue;
            }
            if (e.getValue() instanceof String && StringUtils.isBlank((String) e.getValue())) {
                continue;
            }
            filtered.put(e.getKey(), e.getValue());
        }
        if (filtered.isEmpty()) {
            return 0;
        }
        StringBuilder sql = new StringBuilder("update ").append(tableName).append(" set ");
        List<Object> args = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Object> e : filtered.entrySet()) {
            if (i++ > 0) {
                sql.append(",");
            }
            sql.append(e.getKey()).append("=?");
            args.add(e.getValue());
        }
        sql.append(" where ").append(whereColumn).append("=?");
        args.add(whereValue);
        return jdbcTemplate.update(sql.toString(), args.toArray());
    }
}