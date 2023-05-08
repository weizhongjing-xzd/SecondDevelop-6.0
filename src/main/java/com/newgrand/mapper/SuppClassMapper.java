package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.SuppClass;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/5/8 19:23
 * @Description: TODO
 */
@Resource
@Mapper
public interface SuppClassMapper extends BaseMapper<SuppClass> {
}
