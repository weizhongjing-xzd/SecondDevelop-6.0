package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.CgPayD;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/9/27 17:43
 * @Description: TODO
 */
@Resource
@Mapper
public interface CgPayDMapper extends BaseMapper<CgPayD> {
}
