package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.CgPayM;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/31 14:47
 * @Description: TODO
 */
@Resource
@Mapper
public interface CgPayMMapper extends BaseMapper<CgPayM> {
}
