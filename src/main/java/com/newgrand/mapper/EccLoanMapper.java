package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.EccLoan;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/29 18:30
 * @Description: TODO
 */
@Resource
@Mapper
public interface EccLoanMapper extends BaseMapper<EccLoan> {
}
