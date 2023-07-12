package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.HrEpmStation;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/7/12 14:37
 * @Description: TODO
 */
@Resource
@Mapper
public interface HrEpmStationMapper extends BaseMapper<HrEpmStation> {
}
