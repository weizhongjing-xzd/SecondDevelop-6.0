package com.newgrand.utils.i8Helper;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.sql.DataSource;

/**
 * packageName com.newgrand.utils.i8Helper
 *
 * @author JiaMinquan
 * @version 1.0
 * @className DsUtil
 * @date 2026/3/29
 * @description TODO 多数据库工具
 */

@Component
public class DsUtil {

    @Resource
    private DataSource dataSource;

    /**
     * 获取 MySQL (master) JdbcTemplate
     */
    public JdbcTemplate mysql() {
        DynamicRoutingDataSource ds = (DynamicRoutingDataSource) dataSource;
        return new JdbcTemplate(ds.getDataSource("master"));
    }

    /**
     * 获取 SQLServer JdbcTemplate
     */
    public JdbcTemplate sqlserver() {
        DynamicRoutingDataSource ds = (DynamicRoutingDataSource) dataSource;
        return new JdbcTemplate(ds.getDataSource("sqlserver"));
    }

}
