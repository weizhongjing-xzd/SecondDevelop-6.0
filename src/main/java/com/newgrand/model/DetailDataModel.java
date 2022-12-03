package com.newgrand.model;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/7/12 16:30
 */
@Data
public class DetailDataModel {

    /**
     * 名称
     */
    private String name;

    /**
     * 表名
     */
    private String tableName;

    /**
     * 附件表名
     */
    private String fileName;

    /**
     * 附件数据
     */
    private List<AsrQueryModel> filesInfo;

    /**
     * 数据
     */
    private List<Map<String,Object>> data;
}
