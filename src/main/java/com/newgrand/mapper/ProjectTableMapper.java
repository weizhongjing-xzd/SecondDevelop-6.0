package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.ProjectTable;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/4 10:50
 * @Description: TODO
 */
@Resource
@Mapper
public interface ProjectTableMapper extends BaseMapper<ProjectTable> {
}
