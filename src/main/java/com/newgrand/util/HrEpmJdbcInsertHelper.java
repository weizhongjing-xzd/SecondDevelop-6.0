package com.newgrand.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class HrEpmJdbcInsertHelper {

    private static final Set<String> TABLES_WITH_SYSTYPE = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "hr_epm_work",
            "hr_epm_edu",
            "hr_epm_base",
            "hr_epm_link"
    )));

    private HrEpmJdbcInsertHelper() {
    }

    public static void insert(JdbcTemplate jdbcTemplate, String tableName, Map<String, Object> columns) {
        applyNgInsertDefaults(tableName, columns);
        Map<String, Object> filtered = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : columns.entrySet()) {
            if (e.getValue() == null) {
                continue;
            }
            if (e.getValue() instanceof String && StringUtils.isBlank((String) e.getValue())) {
                continue;
            }
            filtered.put(e.getKey(), e.getValue());
        }
        if (!filtered.containsKey("phid")) {
            throw new IllegalArgumentException("insert " + tableName + " 缺少 phid");
        }
        if (filtered.size() <= 1) {
            throw new IllegalArgumentException("insert " + tableName + " 除 phid 外无有效字段");
        }
        StringBuilder sql = new StringBuilder("insert into ").append(tableName).append(" (");
        List<Object> args = new ArrayList<>();
        int i = 0;
        for (String col : filtered.keySet()) {
            if (i++ > 0) {
                sql.append(",");
            }
            sql.append(col);
        }
        sql.append(") values (");
        for (int j = 0; j < filtered.size(); j++) {
            if (j > 0) {
                sql.append(",");
            }
            sql.append("?");
        }
        sql.append(")");
        args.addAll(filtered.values());
        jdbcTemplate.update(sql.toString(), args.toArray());
    }

    /**
     * 直插 i8 人事表时补 NG/审计列（联调默认 0，与 {@link com.newgrand.service.impl.UipLog} 一致）。
     * 覆盖 8 张表结构里常见的 ng_* / creator / 时间戳。
     */
    private static void applyNgInsertDefaults(String tableName, Map<String, Object> columns) {
        Date now = new Date();
        if (TABLES_WITH_SYSTYPE.contains(tableName)) {
            putIfAbsent(columns, "systype", 0);
        }
        putIfAbsent(columns, "creator", 0L);
        putIfAbsent(columns, "editor", 0L);
        putIfAbsent(columns, "ng_insert_dt", now);
        putIfAbsent(columns, "ng_update_dt", now);
        putIfAbsent(columns, "ng_record_ver", 1);
        putIfAbsent(columns, "cur_orgid", 0L);
        putIfAbsent(columns, "ng_phid_cu", 0L);
        putIfAbsent(columns, "ng_phid_bp", 0L);
        putIfAbsent(columns, "ng_phid_org", 0L);
        putIfAbsent(columns, "ng_phid_ui_scheme", 0L);
        putIfAbsent(columns, "ng_phid_original", 0L);
        putIfAbsent(columns, "ng_orgid_original", 0L);
        putIfAbsent(columns, "ng_sv_search_key", 0L);
        putIfAbsent(columns, "ng_sd_search_key", 0L);
        putIfAbsent(columns, "ng_share_sign", 0);
    }

    private static void putIfAbsent(Map<String, Object> columns, String key, Object value) {
        if (!columns.containsKey(key)) {
            columns.put(key, value);
        }
    }
}