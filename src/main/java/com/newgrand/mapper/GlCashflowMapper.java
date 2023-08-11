package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.GlCashflow;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/4/9 20:30
 * @Description: TODO
 */
@Resource
@Mapper
public interface GlCashflowMapper extends BaseMapper<GlCashflow> {
}
