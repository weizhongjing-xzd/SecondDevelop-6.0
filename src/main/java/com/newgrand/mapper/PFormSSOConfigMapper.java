package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.PFormSSOConfig;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/4/24 17:33
 * @Description: TODO
 */
@Resource
@Mapper
public interface PFormSSOConfigMapper extends BaseMapper<PFormSSOConfig> {
}
