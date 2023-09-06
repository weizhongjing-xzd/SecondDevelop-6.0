package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.EccPayback;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/9/6 22:52
 * @Description: TODO
 */
@Resource
@Mapper
public interface EccPaybackMapper extends BaseMapper<EccPayback> {
}
