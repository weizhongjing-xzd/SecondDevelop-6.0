package com.newgrand.model;

import lombok.Data;

import java.util.List;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/7/5 13:08
 */
@Data
public class QueryResModel<T>{


    /**
     * 接口状态
     */
    private Integer status;

    /**
     * 成功失败状态
     */
    private Boolean success;

    /**
     * 返回成功或失败消息
     */
    private String message = "调用成功！";

    /**
     * 返回结果集
     */
    private List<T> data;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 总数
     */
    private Integer total = 0;

    /**
     * 总页数
     */
    private Integer pages = 1;

    /**
     * 当前页条数
     */
    private Integer pageSize = 20;
}
